package com.wcf.aicodehelper.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 会话消息实体，对应 ai_chat_message 表
 */
@Data
public class ChatMessage {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /** 消息 ID */
    private Long id;

    /** 所属会话 ID：不返回给前端，保持接口字段与改造前一致 */
    @JsonIgnore
    private Long sessionId;

    /** 角色：user / ai */
    private String role;

    /** 消息内容 */
    private String content;

    /** 创建时间：以 time（HH:mm）形式返回给前端 */
    @JsonIgnore
    private LocalDateTime createdAt;

    /**
     * 前端展示用的时间字段，序列化为 "time"
     */
    public String getTime() {
        return createdAt == null ? null : createdAt.format(TIME_FORMATTER);
    }

}
