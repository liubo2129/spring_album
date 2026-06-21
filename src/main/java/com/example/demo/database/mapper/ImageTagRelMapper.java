package com.example.demo.database.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.database.entity.ImageTagRel;
import com.example.demo.database.entity.Tag;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ImageTagRelMapper extends BaseMapper<ImageTagRel> {

    @Select("SELECT t.id, t.name FROM tag t INNER JOIN image_tag_rel r ON t.id = r.tag_id WHERE r.image_id = #{imageId}")
    List<Tag> findTagsByImageId(@Param("imageId") Long imageId);

    @Delete("DELETE FROM image_tag_rel WHERE image_id = #{imageId}")
    void deleteByImageId(@Param("imageId") Long imageId);
}
