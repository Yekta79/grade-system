package com.jxust.grade.mapper;

import com.jxust.grade.entity.Score;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * 成绩持久层
 */
@Mapper
public interface ScoreMapper {

    /** 按教学任务取班级学生名单（左连接成绩，未录入的学生也会返回） */
    @Select("""
            select s.id as studentId, s.student_no as studentNo, s.name as studentName,
                   sc.id, sc.usual_score, sc.exam_score, sc.total_score, sc.grade_point, ifnull(sc.status, 0) as status
            from student s
            left join score sc on sc.student_id = s.id and sc.task_id = #{taskId}
            where s.clazz_id = (select clazz_id from teaching_task where id = #{taskId})
            order by s.student_no
            """)
    List<Score> listByTask(Long taskId);

    @Select("""
            <script>
            select sc.*, s.student_no, s.name as student_name, cl.class_name, c.course_name, c.course_code,
                   c.credit, te.name as teacher_name, se.semester_name, se.id as semester_id, c.course_type
            from score sc
            join student s on sc.student_id = s.id
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            join teacher te on t.teacher_id = te.id
            join semester se on t.semester_id = se.id
            join clazz cl on s.clazz_id = cl.id
            where sc.student_id = #{studentId}
              and sc.status = 1
              <if test="semesterId != null">and t.semester_id = #{semesterId}</if>
            order by se.start_date desc, c.course_code
            </script>
            """)
    List<Score> listByStudent(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    @Select("select * from score where id = #{id}")
    Score findById(Long id);

    @Insert("""
            insert into score(task_id, student_id, usual_score, exam_score, total_score, grade_point, status, update_time)
            values(#{taskId}, #{studentId}, #{usualScore}, #{examScore}, #{totalScore}, #{gradePoint}, #{status}, now())
            on duplicate key update
              usual_score = values(usual_score), exam_score = values(exam_score),
              total_score = values(total_score), grade_point = values(grade_point),
              status = values(status), update_time = now()
            """)
    int upsert(Score score);

    @Update("update score set status = 1, submit_time = now() where task_id = #{taskId}")
    int submitByTask(Long taskId);

    @Update("update score set status = 0, submit_time = null where task_id = #{taskId}")
    int unlockByTask(Long taskId);

    @Select("select count(*) from score where task_id = #{taskId} and status = 0")
    int countDraft(Long taskId);

    @Select("""
            select round(ifnull(sum(sc.grade_point * c.credit) / nullif(sum(c.credit), 0), 0), 2) as gpa,
                   round(ifnull(avg(sc.total_score), 0), 1) as avgScore,
                   count(*) as courseCount,
                   ifnull(sum(c.credit), 0) as totalCredit,
                   ifnull(sum(case when sc.total_score < 60 then 1 else 0 end), 0) as failCount
            from score sc
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            where sc.student_id = #{studentId} and sc.status = 1
            """)
    Map<String, Object> studentSummary(Long studentId);

    @Select("""
            select se.semester_name as semesterName,
                   round(ifnull(sum(sc.grade_point * c.credit) / nullif(sum(c.credit), 0), 0), 2) as gpa,
                   round(ifnull(avg(sc.total_score), 0), 1) as avgScore
            from score sc
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            join semester se on t.semester_id = se.id
            where sc.student_id = #{studentId} and sc.status = 1
            group by se.id, se.semester_name, se.start_date
            order by se.start_date
            """)
    List<Map<String, Object>> semesterTrend(Long studentId);
}
