package com.example.demo.database.entity;

import com.baomidou.mybatisplus.annotation.TableName;

@TableName("image_tag_rel")
public class ImageTagRel {

    private Long imageId;

    private Long tagId;

    public Long getImageId() {
        return imageId;
    }

    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }
}
