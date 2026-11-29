package com.ziheng.ai.infrastructure.aimessage.controller;

import com.ziheng.ai.infrastructure.aimessage.domain.dto.AiChatMessageQuery;
import com.ziheng.ai.infrastructure.aimessage.domain.vo.AiChatMessageVO;
import com.ziheng.ai.infrastructure.aimessage.service.AiChatMessageService;
import com.ziheng.common.core.domain.PageResult;
import com.ziheng.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai/chat/message")
@Tag(name = "AI聊天消息接口")
public class AiChatMessageController {
    private final AiChatMessageService aiChatMessageService;

    public AiChatMessageController(AiChatMessageService aiChatMessageService) {
        this.aiChatMessageService = aiChatMessageService;
    }

    /**
     * 会话消息分页查询（第1页最新，向上滚动继续加载更早消息）
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询会话消息")
    public R<PageResult<AiChatMessageVO>> messages(@Valid AiChatMessageQuery query) {
        return R.ok(aiChatMessageService.pageMessages(query));
    }
}
