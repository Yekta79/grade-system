package com.jxust.grade.mapper;

import com.jxust.grade.entity.TeachingTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教学任务持久层
 */
@Mapper
public interface TaskMapper {

    String BASE = "select t.*, s.semester_name, c.course_code, c.course_name, c.credit, "
            + "te.name as teacher_name, cl.class_name, "
            + "(select count(*) from student st where st.clazz_id = t.clazz_id) as student_count, "
            + "(select count(*) from score sc where sc.task_id = t.id and sc.status = 1) as submitted_count "
            + "from teaching_task t "
            + "left join semester s on t.semester_id = s.id "
            + "left join course c on t.course_id = c.id "
            + "left join teacher te on t.teacher_id = te.id "
            + "left join clazz cl on t.clazz_id = cl.id ";

    @Select("""
            <script>
            """ + BASE + """
            <where>
              <if test="kw != null">and (c.course_name like #{kw} or te.name like #{kw} or cl.class_name like #{kw})</if>
              <if test="semesterId != null">and t.semester_id = #{semesterId}</if>
              <if test="teacherId != null">and t.teacher_id = #{teacherId}</if>
              <if test="clazzId != null">and t.clazz_id = #{clazzId}</if>
            </where>
            order by s.start_date desc, c.course_code
            limit #{offset}, #{limit}
            </script>
            """)
    List<TeachingTask> page(@Param("kw") String kw, @Param("semesterId") Long semesterId,
                            @Param("teacherId") Long teacherId, @Param("clazzId") Long clazzId,
                            @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            <script>
            select count(*) from teaching_task t
            left join course c on t.course_id = c.id
            left join teacher te on t.teacher_id = te.id
            left join clazz cl on t.clazz_id = cl.id
            <where>
              <if test="kw != null">and (c.course_name like #{kw} or te.name like #{kw} or cl.class_name like #{kw})</if>
              <if test="semesterId != null">and t.semester_id = #{semesterId}</if>
              <if test="teacherId != null">and t.teacher_id = #{teacherId}</if>
              <if test="clazzId != null">and t.clazz_id = #{clazzId}</if>
            </where>
            </script>
            """)
    long count(@Param("kw") String kw, @Param("semesterId") Long semesterId,
               @Param("teacherId") Long teacherId, @Param("clazzId") Long clazzId);

    @Select(BASE + "where t.id = #{id}")
    TeachingTask findById(Long id);

    @Select(BASE + "where t.teacher_id = #{teacherId} order by s.start_date desc, c.course_code")
    List<TeachingTask> listByTeacher(Long teacherId);

    @Insert("insert into teaching_task(semester_id, course_id, teacher_id, clazz_id, class_time, classroom, status, create_time) " +
            "values(#{semesterId}, #{courseId}, #{teacherId}, #{clazzId}, #{classTime}, #{classroom}, 1, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeachingTask task);

    @Update("update teaching_task set semester_id = #{semesterId}, course_id = #{courseId}, teacher_id = #{teacherId}, " +
            "clazz_id = #{clazzId}, class_time = #{classTime}, classroom = #{classroom}, status = #{status} where id = #{id}")
    int update(TeachingTask task);

    @Delete("delete from teaching_task where id = #{id}")
    int delete(Long id);

    @Select("select count(*) from teaching_task where semester_id = #{semesterId} and course_id = #{courseId} " +
            "and teacher_id = #{teacherId} and clazz_id = #{clazzId}")
    int countDuplicate(@Param("semesterId") Long semesterId, @Param("courseId") Long courseId,
                       @Param("teacherId") Long teacherId, @Param("clazzId") Long clazzId);

    @Select("select count(*) from score where task_id = #{taskId}")
    int countScore(Long taskId);

    @Select("select count(*) from teaching_task where teacher_id = #{teacherId}")
    int countByTeacher(Long teacherId);
}
