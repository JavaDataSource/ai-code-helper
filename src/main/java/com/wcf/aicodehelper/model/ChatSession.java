package com.wcf.aicodehelper.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 聊天会话实体，对应 ai_chat_session 表
 */
@Data
public class ChatSession {

    /** 会话 ID（同时作为 LangChain4j 的 memoryId） */
    private Long id;

    /** 所属用户 ID */
    private Long userId;

    /** 会话标题（首条消息自动生成） */
    private String title;

    /** 创建时间：不返回给前端，保持接口字段与改造前一致 */
    @JsonIgnore
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

}
