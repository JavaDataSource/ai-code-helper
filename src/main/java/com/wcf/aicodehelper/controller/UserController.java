package com.wcf.aicodehelper.controller;

import com.wcf.aicodehelper.service.UserService;
import com.wcf.aicodehelper.user.AuthInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户体系接口：注册 / 登录 / 登出 / 当前用户
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 注册：用户名 2-20 字符、密码 6-64 字符，用户名重复返回 400
     * POST /api/user/register  {"username": "xx", "password": "xx"}
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        try {
            Long userId = userService.register(body.get("username"), body.get("password"));
            return ResponseEntity.ok(Map.of("id", userId, "message", "注册成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * 登录：成功后写入 HttpSession（JSESSIONID Cookie），失败返回 400
     * POST /api/user/login  {"username": "xx", "password": "xx"}
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body,
                                                     HttpServletRequest request) {
        try {
            UserService.UserView user = userService.login(body.get("username"), body.get("password"));
            HttpSession session = request.getSession(true);
            // 登录成功后轮换 session id，防止会话固定攻击
            request.changeSessionId();
            session.setAttribute(AuthInterceptor.SESSION_USER_ID, user.id());
            session.setAttribute(AuthInterceptor.SESSION_USERNAME, user.username());
            return ResponseEntity.ok(Map.of("id", user.id(), "username", user.username(), "message", "登录成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * 登出：销毁 HttpSession
     * POST /api/user/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(Map.of("message", "已退出登录"));
    }

    /**
     * 当前登录用户（未登录时返回 401）
     * GET /api/user/current
     */
    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> current(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(AuthInterceptor.SESSION_USER_ID) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("code", 401, "message", "未登录"));
        }
        return ResponseEntity.ok(Map.of(
                "id", session.getAttribute(AuthInterceptor.SESSION_USER_ID),
                "username", session.getAttribute(AuthInterceptor.SESSION_USERNAME)
        ));
    }

}
