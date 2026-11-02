package com.wcf.aicodehelper.service;

import com.wcf.aicodehelper.mapper.ChatMemoryMapper;
import com.wcf.aicodehelper.mapper.ChatMessageMapper;
import com.wcf.aicodehelper.mapper.ChatSessionMapper;
import com.wcf.aicodehelper.model.ChatMemory;
import com.wcf.aicodehelper.model.ChatMessage;
import com.wcf.aicodehelper.model.ChatSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * 历史会话管理服务：会话的增删改查 + 消息追加，会话严格归属当前登录用户
 */
@Service
public class ChatHistoryService {

    private final ChatSessionMapper sessionMapper;
    private final ChatMessageMapper messageMapper;
    private final ChatMemoryMapper memoryMapper;

    private static final int MAX_TITLE_LENGTH = 30;

    public ChatHistoryService(ChatSessionMapper sessionMapper, ChatMessageMapper messageMapper,
                              ChatMemoryMapper memoryMapper) {
        this.sessionMapper = sessionMapper;
        this.messageMapper = messageMapper;
        this.memoryMapper = memoryMapper;
    }

    /**
     * 新建空会话，返回会话 id（即后续对话用的 memoryId）
     */
    public long createSession(long userId) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        sessionMapper.insert(session);
        return session.getId();
    }

    /**
     * 当前用户的会话列表，最近更新的在前
     */
    public List<ChatSession> listSessions(long userId) {
        return sessionMapper.listByUser(userId);
    }

    /**
     * 校验会话归属：会话不存在（404）或不属于当前用户（403）时抛出异常
     */
    public void ensureOwnSession(long sessionId, long userId) {
        ChatSession session = sessionMapper.findById(sessionId);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "会话不存在");
        }
        if (session.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "无权访问该会话");
        }
    }

    /**
     * 追加一条消息（role: user / ai），同时更新会话时间并在首条用户消息时生成标题
     */
    public void appendMessage(long sessionId, long userId, String role, String content) {
        ensureOwnSession(sessionId, userId);
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);
        messageMapper.insert(message);
        // 首条用户消息成为会话标题
        if ("user".equals(role)) {
            sessionMapper.initTitle(sessionId, buildTitle(content));
        }
        sessionMapper.touch(sessionId);
    }

    /**
     * 重命名会话
     */
    public void renameSession(long sessionId, long userId, String title) {
        ensureOwnSession(sessionId, userId);
        sessionMapper.rename(sessionId, buildTitle(title));
    }

    /**
     * 删除会话：连同消息与 LangChain4j 会话记忆一起清理
     */
    public void deleteSession(long sessionId, long userId) {
        ensureOwnSession(sessionId, userId);
        messageMapper.deleteBySession(sessionId);
        memoryMapper.deleteById(sessionId);
        sessionMapper.deleteById(sessionId);
    }

    /**
     * 会话历史消息（用于前端加载后回显）
     */
    public List<ChatMessage> listMessages(long sessionId, long userId) {
        ensureOwnSession(sessionId, userId);
        return messageMapper.listBySession(sessionId);
    }

    /** 从首条消息生成会话标题：压缩空白 + 截断 */
    private String buildTitle(String message) {
        String text = message == null ? "" : message.replaceAll("\\s+", " ").trim();
        if (text.length() > MAX_TITLE_LENGTH) {
            text = text.substring(0, MAX_TITLE_LENGTH) + "…";
        }
        return text.isEmpty() ? "新会话" : text;
    }

}
