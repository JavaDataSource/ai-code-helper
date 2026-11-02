package com.wcf.aicodehelper.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应 ai_user 表
 */
@Data
public class User {

    /** 用户 ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** PBKDF2 密码哈希 */
    private String passwordHash;

    /** 密码盐 */
    private String salt;

    /** 创建时间 */
    private LocalDateTime createdAt;

}
