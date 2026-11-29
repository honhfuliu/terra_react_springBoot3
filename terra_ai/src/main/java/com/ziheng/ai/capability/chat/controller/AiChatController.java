package com.ziheng.ai.capability.chat.controller;

import com.ziheng.ai.capability.chat.domain.dto.AiChatSendDTO;
import com.ziheng.ai.capability.chat.event.AiChatStreamEvent;
import com.ziheng.ai.capability.chat.service.AiChatService;
import com.ziheng.ai.infrastructure.aisession.service.AiChatSessionService;
import com.ziheng.ai.infrastructure.aimodel.domain.vo.AiModelOptionVO;
import com.ziheng.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/ai/chat")
@Tag(name = "AI聊天接口")
public class AiChatController {

    private final AiChatService aiChatService;

    private final AiChatSessionService aiChatSessionService;


    public AiChatController(AiChatService aiChatService, AiChatSessionService aiChatSessionService) {
        this.aiChatService = aiChatService;
        this.aiChatSessionService = aiChatSessionService;
    }


    @GetMapping("/models")
    @Operation(summary = "获取可用聊天模型列表")
    public R<List<AiModelOptionVO>> getAIModels(){
        return R.ok(aiChatService.listChatModels());
    }

    /**
     * AI 流式聊天
     *
     * @param dto 聊天请求参数
     * @return SSE 事件流
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式聊天")
    public Flux<ServerSentEvent<AiChatStreamEvent>> streamMessage(@RequestBody AiChatSendDTO dto) {
        return aiChatService.streamMessage(dto)
                .map(event -> ServerSentEvent
                        .<AiChatStreamEvent>builder()
                        .event(event.getType())
                        .data(event)
                        .build());
    }
}
