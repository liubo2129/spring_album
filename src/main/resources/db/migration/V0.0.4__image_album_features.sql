-- Add description and file metadata columns to image table
ALTER TABLE image
    ADD COLUMN description    TEXT         NULL     COMMENT 'image description' AFTER title,
    ADD COLUMN original_name  VARCHAR(512) NOT NULL DEFAULT '' COMMENT 'original uploaded filename' AFTER url,
    ADD COLUMN file_size      BIGINT       NOT NULL DEFAULT 0  COMMENT 'file size in bytes' AFTER original_name,
    ADD COLUMN content_type   VARCHAR(128) NOT NULL DEFAULT '' COMMENT 'MIME content type' AFTER file_size;

-- Album table
CREATE TABLE IF NOT EXISTS album (
    id              BIGINT       PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(128) NOT NULL COMMENT 'album name',
    description     TEXT         NULL     COMMENT 'album description',
    cover_image_id  BIGINT       NULL     COMMENT 'cover image id',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_cover_image (cover_image_id)
) COMMENT 'albums';

-- Album-image many-to-many relation
CREATE TABLE IF NOT EXISTS album_image_rel (
    album_id  BIGINT NOT NULL,
    image_id  BIGINT NOT NULL,
    PRIMARY KEY (album_id, image_id),
    INDEX idx_image_id (image_id)
) COMMENT 'album-image relations';
