ALTER TABLE user ADD COLUMN nick_name VARCHAR(100) DEFAULT '' COMMENT '昵称' AFTER password;
ALTER TABLE user ADD COLUMN avatar VARCHAR(512) DEFAULT '' COMMENT '当前头像 MinIO object key' AFTER nick_name;

CREATE TABLE IF NOT EXISTS user_avatar_history (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50) NOT NULL COMMENT '用户名',
    avatar_key  VARCHAR(512) NOT NULL COMMENT 'MinIO object key',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) COMMENT '用户历史头像，每人最多保留5个';
