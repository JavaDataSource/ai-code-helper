package com.wcf.aicodehelper.controller;

import com.wcf.aicodehelper.ai.AiCodeHelperService;
import com.wcf.aicodehelper.service.ChatHistoryService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * AI 对话接口（受登录拦截器保护，会话必须归属当前登录用户）
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private AiCodeHelperService aiCodeHelperService;

    @Resource
    private ChatHistoryService chatHistoryService;

    /**
     * SSE 流式接口
     * 我们平时开发的大多数接口都是同步接口，也就是等后端处理完再返回
     * 但是对于 AI 应用，特别是响应时间较长的对话类应用，可能会让用户失去耐心等待
     * 因此推荐使用 SSE（Server-Sent Events）技术实现实时流式输出，类似打字机效果，大幅提升用户体验
     *
     * 历史会话管理：用户消息先落库；AI 回复在流结束后完整落库，用于前端历史回显
     * @param memoryId 会话 id（chat_session 主键，即 LangChain4j 的会话记忆 id）
     * @param message 用户消息
     */
    @GetMapping("/chat")
    public Flux<ServerSentEvent<String>> chat(long memoryId, String message, HttpServletRequest request) {
        long userId = userId(request);
        // 会话归属校验：不存在或非本人会话直接拒绝
        chatHistoryService.ensureOwnSession(memoryId, userId);
        // 用户消息先落库（首条消息同时生成会话标题）
        chatHistoryService.appendMessage(memoryId, userId, "user", message);

        StringBuilder reply = new StringBuilder();
        return aiCodeHelperService.chatStream(memoryId, message)
                .doOnNext(reply::append)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .build())
                // 流式传输完成后，把 AI 的完整回复落库
                .doOnComplete(() -> chatHistoryService.appendMessage(memoryId, userId, "ai", reply.toString()))
                .doOnError(e -> chatHistoryService.appendMessage(memoryId, userId, "ai",
                        reply.length() > 0 ? reply + "\n\n[生成中断]" : "[抱歉，连接服务失败]"));
    }

    private long userId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("拦截器未提供 userId");
        }
        return userId;
    }

}
