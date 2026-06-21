package com.example.demo.database.entity;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("album_image_rel")
public class AlbumImageRel {

    private Long albumId;
    private Long imageId;

    public Long getAlbumId() {
        return albumId;
    }

    public void setAlbumId(Long albumId) {
        this.albumId = albumId;
    }

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }
}
