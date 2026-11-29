package com.ziheng.ai.infrastructure.aimessage.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ziheng.ai.infrastructure.aimessage.domain.dto.AiChatMessageQuery;
import com.ziheng.ai.infrastructure.aimessage.domain.AiChatMessage;
import com.ziheng.ai.infrastructure.aimessage.domain.vo.AiChatMessageVO;
import com.ziheng.ai.infrastructure.aisession.domain.AiChatSession;
import com.ziheng.ai.infrastructure.aimessage.mapper.AiChatMessageMapper;
import com.ziheng.ai.infrastructure.aimessage.service.AiChatMessageService;
import com.ziheng.ai.infrastructure.aisession.service.AiChatSessionService;
import com.ziheng.ai.capability.rag.domain.vo.AiRagSource;
import com.ziheng.ai.infrastructure.aimodel.domain.AiModel;
import com.ziheng.ai.infrastructure.aiprovider.domain.AiProvider;
import com.ziheng.common.core.domain.PageResult;
import com.ziheng.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
* @author Administrator
* @description 针对表【ai_chat_message(AI聊天消息表)】的数据库操作Service实现
* @createDate 2026-11-09 21:46:26
*/
@Service
@AllArgsConstructor
public class AiChatMessageServiceImpl extends ServiceImpl<AiChatMessageMapper, AiChatMessage>
    implements AiChatMessageService{

    private final Logger log = LoggerFactory.getLogger(getClass());

    private final AiChatSessionService aiChatSessionService;

    private final ObjectMapper objectMapper;



    /**
     * 保存用户消息
     * @param sessionId 会话ID
     * @param message 消息内容
     * @return 消息实体
     */
    @Override
    public AiChatMessage saveUserMessage(Long sessionId, String message) {
        AiChatMessage chatMessage = new AiChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setRole("USER");
        chatMessage.setContent(message);
        chatMessage.setCreateTime(new Date());
        baseMapper.insert(chatMessage);
        return chatMessage;
    }
    /**
     * 保存助手消息
     * @param sessionId 会话ID
     * @param content 消息内容
     * @param model 模型
     * @param provider 提供商
     * @param sourcesJson 源数据JSON
     * @return 消息实体
     */
    @Override
    public AiChatMessage saveAssistantMessage(Long sessionId, String content, AiModel model, AiProvider provider, Integer totalTokens, String sourcesJson) {
        AiChatMessage chatMessage = new AiChatMessage();
        chatMessage.setSessionId(sessionId);
        chatMessage.setRole("ASSISTANT");
        chatMessage.setContent(content);
        chatMessage.setTokenCount(totalTokens);
        // 模型快照
        chatMessage.setModelId(model.getId());
        chatMessage.setModelCode(model.getModelCode());
        chatMessage.setModelName(model.getModelName());
        chatMessage.setSources(sourcesJson);
        // 提供商快照
        chatMessage.setProviderId(provider.getId());
        chatMessage.setProviderName(provider.getProviderName());
        chatMessage.setCreateTime(new Date());
        baseMapper.insert(chatMessage);
        return chatMessage;
    }

    /**
     * 加载会话上下文
     * @param sessionId 会话ID
     * @return 消息列表
     */
    @Override
    public List<Message> loadConversationContext(Long sessionId) {
        List<AiChatMessage> historyMessages = baseMapper.selectList(
                new LambdaQueryWrapper<AiChatMessage>()
                        .eq(AiChatMessage::getSessionId, sessionId)
                        .orderByAsc(AiChatMessage::getId)
                        .last("LIMIT 30"));
        List<Message> messages = new ArrayList<>();
        for (AiChatMessage message : historyMessages) {
            if ("USER".equals(message.getRole())) {
                messages.add(new UserMessage(message.getContent()));
                continue;
            }
            if ("ASSISTANT".equals(message.getRole())) {
                messages.add(new AssistantMessage(message.getContent()));
                continue;
            }
            throw new BusinessException("不支持的聊天消息类型");
        }
        return messages;
    }

    @Override
    public PageResult<AiChatMessageVO> pageMessages(AiChatMessageQuery query) {
        // 校验会话存在且属于当前登录用户
        Long userId = StpUtil.getLoginIdAsLong();
        AiChatSession session = aiChatSessionService.getById(query.getSessionId());
        if (session == null) {
            throw new BusinessException("聊天会话不存在");
        }
        if (!userId.equals(session.getUserId())) {
            throw new BusinessException("无权访问该聊天会话");
        }

        // 按id倒序分页：第1页为最新消息，pageNum递增即加载更早的消息
        Page<AiChatMessage> page = Page.of(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<AiChatMessage> wrapper = new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getSessionId, query.getSessionId())
                .orderByDesc(AiChatMessage::getId);
        Page<AiChatMessage> result = page(page, wrapper);

        // 翻转为本页时间正序（旧在上、新在下），前端可直接顺序渲染
        List<AiChatMessage> records = result.getRecords();
        List<AiChatMessageVO> rows = new ArrayList<>(records.size());

        for (int i = records.size() - 1; i >= 0; i--) {
            List<AiRagSource> sourceList = new ArrayList<>();
            if (records.get(i).getSources() != null && !records.get(i).getSources().isBlank()) {
                try {
                    List<AiRagSource> parsed = objectMapper.readValue(
                            records.get(i).getSources(), new TypeReference<List<AiRagSource>>() {});
                    if (parsed != null) {
                        sourceList = parsed;
                    }
                } catch (JsonProcessingException e) {
                    log.warn("解析 sources 失败, sessionId={}, len={}",
                            records.get(i).getSessionId(), records.get(i).getSources().length(), e);
                }
            }
            rows.add(AiChatMessageVO.from(records.get(i), sourceList.isEmpty() ? null : sourceList));
        }
        return PageResult.of(result.getTotal(), rows);
    }
}
