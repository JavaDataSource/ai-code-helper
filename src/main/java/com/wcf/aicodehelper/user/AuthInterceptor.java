package com.wcf.aicodehelper.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录校验拦截器：未登录用户访问受保护接口时返回 401。
 * 登录成功后 UserService 会把 userId / username 写入 HttpSession。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** HttpSession 中登录用户信息的键名 */
    public static final String SESSION_USER_ID = "loginUserId";
    public static final String SESSION_USERNAME = "loginUsername";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // 预检请求直接放行（配合 CorsConfig）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        Long userId = loginUserId(request);
        if (userId == null) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
            return false;
        }
        // 供 Controller 直接获取当前用户 id
        request.setAttribute("userId", userId);
        return true;
    }

    public static Long loginUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Long) session.getAttribute(SESSION_USER_ID);
    }

}
