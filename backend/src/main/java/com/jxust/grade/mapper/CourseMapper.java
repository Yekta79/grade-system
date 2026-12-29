package com.jxust.grade.mapper;

import com.jxust.grade.entity.Course;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 课程持久层
 */
@Mapper
public interface CourseMapper {

    String BASE = "select c.*, d.dept_name from course c left join department d on c.dept_id = d.id ";

    @Select("""
            <script>
            """ + BASE + """
            <where>
              <if test="kw != null">and (c.course_name like #{kw} or c.course_code like #{kw})</if>
              <if test="courseType != null and courseType != ''">and c.course_type = #{courseType}</if>
            </where>
            order by c.course_code
            limit #{offset}, #{limit}
            </script>
            """)
    List<Course> page(@Param("kw") String kw, @Param("courseType") String courseType,
                      @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from course c
            <where>
              <if test="kw != null">and (c.course_name like #{kw} or c.course_code like #{kw})</if>
              <if test="courseType != null and courseType != ''">and c.course_type = #{courseType}</if>
            </where>
            </script>
            """)
    long count(@Param("kw") String kw, @Param("courseType") String courseType);

    @Select("select * from course order by course_code")
    List<Course> listAll();

    @Select(BASE + "where c.id = #{id}")
    Course findById(Long id);

    @Insert("insert into course(course_code, course_name, credit, hours, course_type, dept_id, status, create_time) " +
            "values(#{courseCode}, #{courseName}, #{credit}, #{hours}, #{courseType}, #{deptId}, #{status}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Course course);

    @Update("update course set course_code = #{courseCode}, course_name = #{courseName}, credit = #{credit}, " +
            "hours = #{hours}, course_type = #{courseType}, dept_id = #{deptId}, status = #{status} where id = #{id}")
    int update(Course course);

    @Delete("delete from course where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from teaching_task where course_id = #{id}")
    int countTask(Long id);
}
