package com.ziheng.ai.capability.rag.service;

import com.ziheng.ai.capability.chat.event.AiChatStreamEvent;
import com.ziheng.ai.capability.rag.domain.dto.AiRagRequest;
import com.ziheng.ai.capability.rag.domain.vo.AiRagResponse;
import reactor.core.publisher.Flux;

public interface AiRagService {
    /**
     * RAG 问答
     *
     * @param request RAG 请求
     * @return RAG 回答
     */
    AiRagResponse chat(AiRagRequest request);

    /**
     * RAG 流式问答（支持会话存储）
     *
     * @param request RAG 请求
     * @return SSE 事件流
     */
    Flux<AiChatStreamEvent> streamChat(AiRagRequest request);
}
