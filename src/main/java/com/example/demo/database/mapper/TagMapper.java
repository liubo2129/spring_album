package com.example.demo.database.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.database.entity.Tag;
import java.util.List;
import org.apache.ibatis.annotations.Select;

public interface TagMapper extends BaseMapper<Tag> {

    @Select("""
        SELECT t.* FROM tag t
        INNER JOIN image_tag_rel r ON t.id = r.tag_id
        GROUP BY t.id
        ORDER BY COUNT(r.image_id) DESC
        LIMIT #{limit}
        """)
    List<Tag> findHotTags(int limit);
}
