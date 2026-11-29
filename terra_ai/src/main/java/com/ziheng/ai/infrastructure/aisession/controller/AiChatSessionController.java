package com.ziheng.ai.infrastructure.aisession.controller;

import com.ziheng.ai.infrastructure.aisession.domain.dto.AiChatSessionQuery;
import com.ziheng.ai.capability.chat.domain.enums.ChatType;
import com.ziheng.ai.infrastructure.aisession.domain.vo.AiChatSessionVO;
import com.ziheng.ai.infrastructure.aisession.domain.dto.AiChatSessionRenameDTO;
import com.ziheng.ai.infrastructure.aisession.service.AiChatSessionService;
import com.ziheng.common.core.domain.PageResult;
import com.ziheng.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai/chat/session")
@Tag(name = "AI聊天会话接口")
public class AiChatSessionController {
    private final AiChatSessionService aiChatSessionService;

    public AiChatSessionController(AiChatSessionService aiChatSessionService) {
        this.aiChatSessionService = aiChatSessionService;
    }

    /**
     * 会话分页查询
     */
    @GetMapping("/session/page")
    @Operation(summary = "分页查询聊天会话")
    public R<PageResult<AiChatSessionVO>> sessions(AiChatSessionQuery query) {
        return R.ok(aiChatSessionService.pageSessions(query, ChatType.CHAT.name()));
    }

    /**
     * 修改会话名称
     */
    @PostMapping("/title")
    @Operation(summary = "修改会话名称")
    public R<Void> renameSession(@Valid @RequestBody AiChatSessionRenameDTO dto) {
        aiChatSessionService.renameSession(dto);
        return R.ok();
    }

    /**
     * 删除会话（连同会话下所有聊天消息一起物理删除）
     */
    @PostMapping("/session/delete/{sessionId}")
    @Operation(summary = "删除会话")
    public R<Void> deleteSession(@PathVariable("sessionId") Long sessionId) {
        aiChatSessionService.deleteSession(sessionId);
        return R.ok();
    }
}
