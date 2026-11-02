package com.wcf.aicodehelper.controller;

import com.wcf.aicodehelper.model.ChatMessage;
import com.wcf.aicodehelper.model.ChatSession;
import com.wcf.aicodehelper.service.ChatHistoryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 历史会话管理接口（受登录拦截器保护，request 中带 userId）
 */
@RestController
public class ChatSessionController {

    private final ChatHistoryService chatHistoryService;

    public ChatSessionController(ChatHistoryService chatHistoryService) {
        this.chatHistoryService = chatHistoryService;
    }

    /**
     * 新建会话（返回会话 id，即对话接口的 memoryId）
     * POST /api/chat-session/create
     */
    @PostMapping("/chat-session/create")
    public Map<String, Object> create(HttpServletRequest request) {
        long userId = userId(request);
        long sessionId = chatHistoryService.createSession(userId);
        return Map.of("sessionId", sessionId);
    }

    /**
     * 当前用户的会话列表
     * GET /api/chat-session/list
     */
    @GetMapping("/chat-session/list")
    public List<ChatSession> list(HttpServletRequest request) {
        return chatHistoryService.listSessions(userId(request));
    }

    /**
     * 加载会话历史消息
     * GET /api/chat-session/{id}/messages
     */
    @GetMapping("/chat-session/{id}/messages")
    public List<ChatMessage> messages(@PathVariable long id, HttpServletRequest request) {
        return chatHistoryService.listMessages(id, userId(request));
    }

    /**
     * 重命名会话
     * POST /api/chat-session/{id}/rename?title=xxx
     */
    @PostMapping("/chat-session/{id}/rename")
    public Map<String, Object> rename(@PathVariable long id, @RequestParam String title,
                                      HttpServletRequest request) {
        chatHistoryService.renameSession(id, userId(request), title);
        return Map.of("message", "已重命名");
    }

    /**
     * 删除会话（连同消息与会话记忆）
     * DELETE /api/chat-session/{id}
     */
    @DeleteMapping("/chat-session/{id}")
    public Map<String, Object> delete(@PathVariable long id, HttpServletRequest request) {
        chatHistoryService.deleteSession(id, userId(request));
        return Map.of("message", "已删除会话");
    }

    private long userId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("拦截器未提供 userId");
        }
        return userId;
    }

}
