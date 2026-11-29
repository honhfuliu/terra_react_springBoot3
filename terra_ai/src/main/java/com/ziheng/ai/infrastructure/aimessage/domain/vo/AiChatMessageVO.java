package com.ziheng.ai.infrastructure.aimessage.domain.vo;

import com.ziheng.ai.capability.rag.domain.vo.AiRagSource;
import com.ziheng.ai.infrastructure.aimessage.domain.AiChatMessage;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * AI 聊天消息响应对象
 */
@Data
public class AiChatMessageVO {

    /**
     * 消息ID
     */
    private Long id;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息角色 USER / ASSISTANT
     */
    private String role;

    /**
     * 使用的模型ID
     */
    private Long modelId;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 提供商名称
     */
    private String providerName;

    /**
     * 消息时间
     */
    private Date createTime;

    private Long sessionId;

    List<AiRagSource> sources;


    public static AiChatMessageVO from(AiChatMessage message, List<AiRagSource> sources) {
        if (message == null) {
            return null;
        }
        AiChatMessageVO vo = new AiChatMessageVO();
        vo.setId(message.getId());
        vo.setContent(message.getContent());
        vo.setRole(message.getRole());
        vo.setModelId(message.getModelId());
        vo.setModelName(message.getModelName());
        vo.setProviderName(message.getProviderName());
        vo.setCreateTime(message.getCreateTime());
        vo.setSessionId(message.getSessionId());
        vo.setSources(sources);
        return vo;
    }
}
