package com.jxust.grade.mapper;

import com.jxust.grade.entity.Student;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 学生持久层
 */
@Mapper
public interface StudentMapper {

    String BASE = "select s.*, c.class_name, c.grade_year as gradeYear, m.major_name, d.dept_name " +
            "from student s left join clazz c on s.clazz_id = c.id " +
            "left join major m on c.major_id = m.id left join department d on m.dept_id = d.id ";

    @Select("""
            <script>
            """ + BASE + """
            <where>
              <if test="kw != null">and (s.name like #{kw} or s.student_no like #{kw})</if>
              <if test="clazzId != null">and s.clazz_id = #{clazzId}</if>
            </where>
            order by s.student_no
            limit #{offset}, #{limit}
            </script>
            """)
    List<Student> page(@Param("kw") String kw, @Param("clazzId") Long clazzId,
                       @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from student s
            <where>
              <if test="kw != null">and (s.name like #{kw} or s.student_no like #{kw})</if>
              <if test="clazzId != null">and s.clazz_id = #{clazzId}</if>
            </where>
            </script>
            """)
    long count(@Param("kw") String kw, @Param("clazzId") Long clazzId);

    @Select(BASE + "where s.id = #{id}")
    Student findById(Long id);

    @Select(BASE + "where s.student_no = #{no}")
    Student findByNo(String no);

    @Insert("insert into student(student_no, name, gender, clazz_id, enroll_year, birthday, phone, email, status, create_time) " +
            "values(#{studentNo}, #{name}, #{gender}, #{clazzId}, #{enrollYear}, #{birthday}, #{phone}, #{email}, #{status}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Student student);

    @Update("update student set student_no = #{studentNo}, name = #{name}, gender = #{gender}, " +
            "clazz_id = #{clazzId}, enroll_year = #{enrollYear}, birthday = #{birthday}, phone = #{phone}, " +
            "email = #{email}, status = #{status} where id = #{id}")
    int update(Student student);

    @Delete("delete from student where id = #{id}")
    int delete(Long id);

    @Select(BASE + "where s.clazz_id = #{clazzId} order by s.student_no")
    List<Student> listByClazz(Long clazzId);
}
