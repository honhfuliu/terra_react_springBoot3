package com.ziheng.ai.capability.rag.controller;

import com.ziheng.ai.infrastructure.aisession.domain.dto.AiChatSessionQuery;
import com.ziheng.ai.capability.chat.domain.enums.ChatType;
import com.ziheng.ai.infrastructure.aisession.domain.vo.AiChatSessionVO;
import com.ziheng.ai.capability.chat.event.AiChatStreamEvent;
import com.ziheng.ai.infrastructure.aisession.service.AiChatSessionService;
import com.ziheng.ai.capability.rag.domain.dto.AiRagRequest;
import com.ziheng.ai.capability.rag.domain.vo.AiRagResponse;
import com.ziheng.ai.capability.rag.service.AiRagService;
import com.ziheng.common.core.domain.PageResult;
import com.ziheng.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * AI 知识库问答控制器
 *
 * @author
 */
@RestController
@RequestMapping("/ai/rag")
public class AiRagController {

    private final AiRagService aiRagService;

    private final AiChatSessionService aiChatSessionService;

    public AiRagController(AiRagService aiRagService, AiChatSessionService aiChatSessionService) {
        this.aiRagService = aiRagService;
        this.aiChatSessionService = aiChatSessionService;
    }

    /**
     * RAG 知识库问答
     *
     * @param request 问答请求
     * @return 问答结果
     */
    @PostMapping("/chat")
    public R<AiRagResponse> chat(@Valid @RequestBody AiRagRequest request) {
        AiRagResponse response = aiRagService.chat(request);

        return R.ok(response);
    }

    /**
     * RAG 流式知识库问答（SSE）
     *
     * @param request 问答请求
     * @return SSE 事件流
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式 RAG 知识库问答")
    public Flux<ServerSentEvent<AiChatStreamEvent>> streamChat(@Valid @RequestBody AiRagRequest request) {
        return aiRagService.streamChat(request)
                .map(event -> ServerSentEvent
                        .<AiChatStreamEvent>builder()
                        .event(event.getType())
                        .data(event)
                        .build());
    }

    /**
     * RAG 会话分页查询（支持 title 模糊查询）
     */
    @GetMapping("/session/page")
    @Operation(summary = "分页查询 RAG 会话")
    public R<PageResult<AiChatSessionVO>> sessions(AiChatSessionQuery query) {
        return R.ok(aiChatSessionService.pageSessions(query, ChatType.RAG.name()));
    }
}
