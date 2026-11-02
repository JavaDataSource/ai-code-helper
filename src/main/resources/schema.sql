-- 自动建表（MySQL，幂等）
-- 说明：统一使用 ai_ 前缀，避免与 ai_project 库中已有的业务表冲突
-- role: user / ai；content 使用 MEDIUMTEXT 以容纳较长的 AI 回复与序列化记忆

CREATE TABLE IF NOT EXISTS ai_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
    username      VARCHAR(50)  NOT NULL COMMENT '用户名',
    password_hash VARCHAR(128) NOT NULL COMMENT 'PBKDF2 密码哈希',
    salt          VARCHAR(64)  NOT NULL COMMENT '密码盐',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ai_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI 编程小助手-用户表';

-- 聊天会话（历史会话管理）
CREATE TABLE IF NOT EXISTS ai_chat_session (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会话 ID',
    user_id    BIGINT       NOT NULL COMMENT '所属用户 ID',
    title      VARCHAR(100) DEFAULT NULL COMMENT '会话标题（首条消息自动生成）',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_ai_chat_session_user (user_id, updated_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI 编程小助手-会话表';

-- 会话消息（完整 UI 历史）
CREATE TABLE IF NOT EXISTS ai_chat_message (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '消息 ID',
    session_id BIGINT      NOT NULL COMMENT '所属会话 ID',
    role       VARCHAR(10) NOT NULL COMMENT '角色：user / ai',
    content    MEDIUMTEXT  NOT NULL COMMENT '消息内容',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_ai_chat_message_session (session_id, id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI 编程小助手-会话消息表';

-- LangChain4j 会话记忆持久化（按 ChatMessageSerializer 序列化的 JSON）
CREATE TABLE IF NOT EXISTS ai_chat_memory (
    memory_id  BIGINT     NOT NULL COMMENT '会话 ID',
    content    MEDIUMTEXT COMMENT '序列化后的消息 JSON',
    updated_at DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (memory_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AI 编程小助手-会话记忆表';
