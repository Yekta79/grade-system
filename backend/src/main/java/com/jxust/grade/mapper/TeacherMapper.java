package com.jxust.grade.mapper;

import com.jxust.grade.entity.Teacher;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教师持久层
 */
@Mapper
public interface TeacherMapper {

    String BASE = "select t.*, d.dept_name from teacher t left join department d on t.dept_id = d.id ";

    @Select("""
            <script>
            """ + BASE + """
            <where>
              <if test="kw != null">and (t.name like #{kw} or t.teacher_no like #{kw})</if>
              <if test="deptId != null">and t.dept_id = #{deptId}</if>
            </where>
            order by t.teacher_no
            limit #{offset}, #{limit}
            </script>
            """)
    List<Teacher> page(@Param("kw") String kw, @Param("deptId") Long deptId,
                       @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from teacher t
            <where>
              <if test="kw != null">and (t.name like #{kw} or t.teacher_no like #{kw})</if>
              <if test="deptId != null">and t.dept_id = #{deptId}</if>
            </where>
            </script>
            """)
    long count(@Param("kw") String kw, @Param("deptId") Long deptId);

    @Select("select * from teacher order by teacher_no")
    List<Teacher> listAll();

    @Select(BASE + "where t.id = #{id}")
    Teacher findById(Long id);

    @Insert("insert into teacher(teacher_no, name, gender, title, dept_id, phone, email, create_time) " +
            "values(#{teacherNo}, #{name}, #{gender}, #{title}, #{deptId}, #{phone}, #{email}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teacher teacher);

    @Update("update teacher set teacher_no = #{teacherNo}, name = #{name}, gender = #{gender}, title = #{title}, " +
            "dept_id = #{deptId}, phone = #{phone}, email = #{email} where id = #{id}")
    int update(Teacher teacher);

    @Delete("delete from teacher where id = #{id}")
    int delete(Long id);
}
