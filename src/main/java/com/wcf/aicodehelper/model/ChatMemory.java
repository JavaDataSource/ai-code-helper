package com.wcf.aicodehelper.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * LangChain4j 会话记忆实体，对应 ai_chat_memory 表
 */
@Data
public class ChatMemory {

    /** 会话 ID */
    private Long memoryId;

    /** 序列化后的消息 JSON */
    private String content;

    /** 更新时间 */
    private LocalDateTime updatedAt;

}
