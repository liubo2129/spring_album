package com.example.demo.database.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.database.entity.AlbumImageRel;
import com.example.demo.database.entity.Image;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface AlbumImageRelMapper extends BaseMapper<AlbumImageRel> {

    @Select("""
        SELECT i.* FROM image i
        INNER JOIN album_image_rel r ON i.id = r.image_id
        WHERE r.album_id = #{albumId}
        ORDER BY i.created_at DESC
        """)
    IPage<Image> findImagesByAlbumId(Page<Image> page, @Param("albumId") Long albumId);

    @Delete("DELETE FROM album_image_rel WHERE album_id = #{albumId}")
    void deleteByAlbumId(@Param("albumId") Long albumId);

    @Delete("DELETE FROM album_image_rel WHERE image_id = #{imageId}")
    void deleteByImageId(@Param("imageId") Long imageId);

    @Select("SELECT COUNT(*) FROM album_image_rel WHERE album_id = #{albumId}")
    int countByAlbumId(@Param("albumId") Long albumId);
}
