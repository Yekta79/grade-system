package com.jxust.grade.mapper;

import com.jxust.grade.entity.User;
import org.apache.ibatis.annotations.*;

/**
 * 用户账号持久层
 */
@Mapper
public interface UserMapper {

    @Select("select * from sys_user where username = #{username}")
    User findByUsername(String username);

    @Select("select * from sys_user where id = #{id}")
    User findById(Long id);

    @Insert("insert into sys_user(username, password, real_name, role, ref_id, status, create_time) " +
            "values(#{username}, #{password}, #{realName}, #{role}, #{refId}, 1, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("update sys_user set password = #{password} where id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Update("update sys_user set last_login_time = now() where id = #{id}")
    int updateLastLogin(Long id);

    @Update("update sys_user set real_name = #{realName}, status = #{status} where id = #{id}")
    int updateBasic(User user);

    @Delete("delete from sys_user where role = #{role} and ref_id = #{refId}")
    int deleteByRef(@Param("role") String role, @Param("refId") Long refId);

    @Select("select count(*) from sys_user where username = #{username}")
    int countByUsername(String username);
}
