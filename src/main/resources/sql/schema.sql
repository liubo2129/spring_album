-- User Login Info: tracks per-user login failure count and lock status
CREATE TABLE user_login_info (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(50)     NOT NULL UNIQUE,
    failed_attempts INT             NOT NULL DEFAULT 0 COMMENT 'consecutive failed login attempts',
    last_fail_time  DATETIME        NULL     COMMENT 'timestamp of the last failed attempt',
    locked_until    DATETIME        NULL     COMMENT 'account locked until this time',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) COMMENT 'user login failure tracking';

-- User Login History: records each login attempt with status
CREATE TABLE user_login_history (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    username        VARCHAR(50)     NOT NULL,
    login_time      DATETIME        NOT NULL COMMENT 'time of the login attempt',
    ip_address      VARCHAR(45)     NULL     COMMENT 'client IP address',
    status          VARCHAR(20)     NOT NULL COMMENT 'SUCCESS / FAILED',
    fail_reason     VARCHAR(255)    NULL     COMMENT 'reason for failure',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_login_time (login_time)
) COMMENT 'user login history';
