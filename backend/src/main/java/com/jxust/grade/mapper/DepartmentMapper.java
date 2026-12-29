package com.jxust.grade.mapper;

import com.jxust.grade.entity.Department;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 院系持久层
 */
@Mapper
public interface DepartmentMapper {

    @Select("""
            <script>
            select * from department
            <where>
              <if test="kw != null">and (dept_name like #{kw} or dept_code like #{kw})</if>
            </where>
            order by dept_code
            limit #{offset}, #{limit}
            </script>
            """)
    List<Department> page(@Param("kw") String kw, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from department
            <where><if test="kw != null">and (dept_name like #{kw} or dept_code like #{kw})</if></where>
            </script>
            """)
    long count(@Param("kw") String kw);

    @Select("select * from department order by dept_code")
    List<Department> listAll();

    @Select("select * from department where id = #{id}")
    Department findById(Long id);

    @Insert("insert into department(dept_code, dept_name, dean, phone, create_time) " +
            "values(#{deptCode}, #{deptName}, #{dean}, #{phone}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Department dept);

    @Update("update department set dept_code = #{deptCode}, dept_name = #{deptName}, " +
            "dean = #{dean}, phone = #{phone} where id = #{id}")
    int update(Department dept);

    @Delete("delete from department where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from major where dept_id = #{id}")
    int countMajor(Long id);
}
