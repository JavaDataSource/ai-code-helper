package com.wcf.aicodehelper.service;

import com.wcf.aicodehelper.mapper.UserMapper;
import com.wcf.aicodehelper.model.User;
import com.wcf.aicodehelper.user.PasswordUtils;
import org.springframework.stereotype.Service;

/**
 * 用户服务：注册 / 登录校验
 */
@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 当前登录用户信息（返回给前端）
     */
    public record UserView(Long id, String username) {
    }

    /**
     * 注册新用户，用户名已存在或格式不合法时抛 IllegalArgumentException
     */
    public Long register(String username, String password) {
        String name = username == null ? "" : username.trim();
        validateUsername(name);
        validatePassword(password);
        if (userMapper.countByUsername(name) > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        user.setUsername(name);
        user.setSalt(PasswordUtils.newSalt());
        user.setPasswordHash(PasswordUtils.hash(password, user.getSalt()));
        userMapper.insert(user);
        return user.getId();
    }

    /**
     * 登录校验，失败时抛 IllegalArgumentException
     */
    public UserView login(String username, String password) {
        User user = username == null ? null : userMapper.findByUsername(username.trim());
        if (user == null || !PasswordUtils.verify(password, user.getSalt(), user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return new UserView(user.getId(), user.getUsername());
    }

    private void validateUsername(String username) {
        if (username.length() < 2 || username.length() > 20) {
            throw new IllegalArgumentException("用户名长度需在 2-20 个字符之间");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 64) {
            throw new IllegalArgumentException("密码长度需在 6-64 个字符之间");
        }
    }

}
