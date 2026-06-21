package com.example.demo.database.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.database.entity.UserAvatarHistory;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserAvatarHistoryMapper extends BaseMapper<UserAvatarHistory> {

    @Select("SELECT * FROM user_avatar_history WHERE username = #{username} ORDER BY created_at DESC")
    List<UserAvatarHistory> findByUsername(@Param("username") String username);

    @Select("SELECT COUNT(*) FROM user_avatar_history WHERE username = #{username}")
    int countByUsername(@Param("username") String username);

    @Delete("DELETE FROM user_avatar_history WHERE username = #{username} ORDER BY created_at ASC LIMIT 1")
    void deleteOldest(@Param("username") String username);
}
