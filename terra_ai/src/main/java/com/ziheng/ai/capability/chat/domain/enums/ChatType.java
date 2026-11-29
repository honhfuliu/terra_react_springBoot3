package com.ziheng.ai.capability.chat.domain.enums;

import lombok.Getter;

@Getter
public enum ChatType {

    /** 普通对话 */
    CHAT,

    /** 检索增强生成 */
    RAG
}
