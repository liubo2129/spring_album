package com.example.demo.database.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.database.entity.Image;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ImageMapper extends BaseMapper<Image> {

    @Select("""
        <script>
        SELECT DISTINCT i.* FROM image i
        INNER JOIN image_tag_rel r ON i.id = r.image_id
        INNER JOIN tag t ON t.id = r.tag_id
        WHERE t.name IN
        <foreach collection='tagNames' item='name' open='(' separator=',' close=')'>
            #{name}
        </foreach>
        <if test='mode == \"and\"'>
            GROUP BY i.id HAVING COUNT(DISTINCT t.id) = #{size}
        </if>
        ORDER BY i.created_at DESC
        </script>
        """)
    IPage<Image> findByTags(Page<Image> page,
                            @Param("tagNames") List<String> tagNames,
                            @Param("mode") String mode,
                            @Param("size") int size);

    @Select("""
        <script>
        SELECT DISTINCT i.* FROM image i
        LEFT JOIN image_tag_rel r ON i.id = r.image_id
        LEFT JOIN tag t ON t.id = r.tag_id
        WHERE 1=1
        <if test='keyword != null and keyword != ""'>
            AND (i.title LIKE CONCAT('%', #{keyword}, '%')
                 OR i.description LIKE CONCAT('%', #{keyword}, '%'))
        </if>
        <if test='tagNames != null and tagNames.size() > 0'>
            AND t.name IN
            <foreach collection='tagNames' item='name' open='(' separator=',' close=')'>
                #{name}
            </foreach>
        </if>
        <if test='mode == \"and\" and tagNames != null and tagNames.size() > 0'>
            GROUP BY i.id HAVING COUNT(DISTINCT t.id) = #{tagCount}
        </if>
        <if test='mode != \"and\" or tagNames == null or tagNames.size() == 0'>
            GROUP BY i.id
        </if>
        ORDER BY i.created_at DESC
        </script>
        """)
    IPage<Image> searchImages(Page<Image> page,
                              @Param("keyword") String keyword,
                              @Param("tagNames") List<String> tagNames,
                              @Param("mode") String mode,
                              @Param("tagCount") int tagCount);
}
