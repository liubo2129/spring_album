CREATE TABLE IF NOT EXISTS image (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    url             VARCHAR(512)    NOT NULL COMMENT 'image storage URL',
    title           VARCHAR(255)    NOT NULL DEFAULT '' COMMENT 'image title',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT 'images';

CREATE TABLE IF NOT EXISTS tag (
    id              BIGINT          PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(64)     NOT NULL COMMENT 'tag name',
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_name (name)
) COMMENT 'tags';

CREATE TABLE IF NOT EXISTS image_tag_rel (
    image_id        BIGINT NOT NULL,
    tag_id          BIGINT NOT NULL,
    PRIMARY KEY (image_id, tag_id),
    INDEX idx_tag_id (tag_id)
) COMMENT 'image-tag relations';
