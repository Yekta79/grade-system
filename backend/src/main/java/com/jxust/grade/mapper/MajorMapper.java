package com.jxust.grade.mapper;

import com.jxust.grade.entity.Major;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 专业持久层
 */
@Mapper
public interface MajorMapper {

    @Select("""
            <script>
            select m.*, d.dept_name from major m left join department d on m.dept_id = d.id
            <where>
              <if test="kw != null">and (m.major_name like #{kw} or m.major_code like #{kw})</if>
              <if test="deptId != null">and m.dept_id = #{deptId}</if>
            </where>
            order by m.major_code
            limit #{offset}, #{limit}
            </script>
            """)
    List<Major> page(@Param("kw") String kw, @Param("deptId") Long deptId,
                     @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from major m
            <where>
              <if test="kw != null">and (m.major_name like #{kw} or m.major_code like #{kw})</if>
              <if test="deptId != null">and m.dept_id = #{deptId}</if>
            </where>
            </script>
            """)
    long count(@Param("kw") String kw, @Param("deptId") Long deptId);

    @Select("select * from major order by major_code")
    List<Major> listAll();

    @Select("select * from major where id = #{id}")
    Major findById(Long id);

    @Insert("insert into major(major_code, major_name, dept_id, degree, duration, create_time) " +
            "values(#{majorCode}, #{majorName}, #{deptId}, #{degree}, #{duration}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Major major);

    @Update("update major set major_code = #{majorCode}, major_name = #{majorName}, dept_id = #{deptId}, " +
            "degree = #{degree}, duration = #{duration} where id = #{id}")
    int update(Major major);

    @Delete("delete from major where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from clazz where major_id = #{id}")
    int countClazz(Long id);
}
