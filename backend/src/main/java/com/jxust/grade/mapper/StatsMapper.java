package com.jxust.grade.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 统计分析持久层：成绩分布、排名、及格率等聚合查询
 */
@Mapper
public interface StatsMapper {

    /** 单个教学任务的成绩分布 */
    @Select("""
            select count(*) as total,
                   ifnull(avg(total_score), 0) as avgScore,
                   ifnull(max(total_score), 0) as maxScore,
                   ifnull(min(total_score), 0) as minScore,
                   sum(case when total_score >= 90 then 1 else 0 end) as excellent,
                   sum(case when total_score >= 80 and total_score < 90 then 1 else 0 end) as good,
                   sum(case when total_score >= 70 and total_score < 80 then 1 else 0 end) as medium,
                   sum(case when total_score >= 60 and total_score < 70 then 1 else 0 end) as pass,
                   sum(case when total_score < 60 then 1 else 0 end) as fail
            from score where task_id = #{taskId} and status = 1
            """)
    Map<String, Object> taskDistribution(Long taskId);

    /** 班级学期排名（按绩点降序） */
    @Select("""
            select s.student_no as studentNo, s.name as studentName,
                   round(avg(sc.total_score), 1) as avgScore,
                   round(sum(sc.grade_point * c.credit) / nullif(sum(c.credit), 0), 2) as gpa,
                   count(*) as courseCount,
                   round(sum(c.credit), 1) as totalCredit,
                   sum(case when sc.total_score < 60 then 1 else 0 end) as failCount
            from score sc
            join student s on sc.student_id = s.id
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            where s.clazz_id = #{clazzId} and sc.status = 1
              and (#{semesterId} is null or t.semester_id = #{semesterId})
            group by s.id, s.student_no, s.name
            order by gpa desc, avgScore desc
            """)
    List<Map<String, Object>> classRank(@Param("clazzId") Long clazzId, @Param("semesterId") Long semesterId);

    /** 各专业平均分与及格率 */
    @Select("""
            select m.major_name as majorName,
                   count(distinct s.id) as studentCount,
                   round(avg(sc.total_score), 1) as avgScore,
                   round(sum(case when sc.total_score >= 60 then 1 else 0 end) * 100 / count(*), 1) as passRate
            from score sc
            join student s on sc.student_id = s.id
            join clazz cl on s.clazz_id = cl.id
            join major m on cl.major_id = m.id
            where sc.status = 1
            group by m.id, m.major_name
            order by avgScore desc
            """)
    List<Map<String, Object>> majorStat();

    /** 各学期平均分与及格率趋势 */
    @Select("""
            select se.semester_name as semesterName,
                   round(avg(sc.total_score), 1) as avgScore,
                   round(sum(case when sc.total_score >= 60 then 1 else 0 end) * 100 / count(*), 1) as passRate,
                   count(*) as recordCount
            from score sc
            join teaching_task t on sc.task_id = t.id
            join semester se on t.semester_id = se.id
            where sc.status = 1
            group by se.id, se.semester_name, se.start_date
            order by se.start_date
            """)
    List<Map<String, Object>> semesterStat();

    /** 课程维度统计（可按学期过滤） */
    @Select("""
            select c.course_name as courseName,
                   count(*) as recordCount,
                   round(avg(sc.total_score), 1) as avgScore,
                   round(sum(case when sc.total_score >= 60 then 1 else 0 end) * 100 / count(*), 1) as passRate,
                   max(sc.total_score) as maxScore,
                   min(sc.total_score) as minScore
            from score sc
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            where sc.status = 1 and (#{semesterId} is null or t.semester_id = #{semesterId})
            group by c.id, c.course_name
            order by avgScore desc
            """)
    List<Map<String, Object>> courseStat(@Param("semesterId") Long semesterId);

    /** 全校绩点排行榜 */
    @Select("""
            select s.student_no as studentNo, s.name as studentName, cl.class_name as className,
                   m.major_name as majorName,
                   round(avg(sc.total_score), 1) as avgScore,
                   round(sum(sc.grade_point * c.credit) / nullif(sum(c.credit), 0), 2) as gpa
            from score sc
            join student s on sc.student_id = s.id
            join clazz cl on s.clazz_id = cl.id
            join major m on cl.major_id = m.id
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            where sc.status = 1 and (#{semesterId} is null or t.semester_id = #{semesterId})
            group by s.id, s.student_no, s.name, cl.class_name, m.major_name
            order by gpa desc, avgScore desc
            limit #{limit}
            """)
    List<Map<String, Object>> gpaRank(@Param("semesterId") Long semesterId, @Param("limit") int limit);

    /** 教师授课统计 */
    @Select("""
            select (select count(*) from teaching_task where teacher_id = #{teacherId}) as taskCount,
                   (select count(distinct sc.student_id) from score sc
                      join teaching_task t on sc.task_id = t.id where t.teacher_id = #{teacherId}) as studentCount,
                   (select count(*) from teaching_task t where t.teacher_id = #{teacherId}
                      and exists(select 1 from score sc where sc.task_id = t.id and sc.status = 1)) as finishedTask,
                   (select ifnull(round(avg(sc.total_score), 1), 0) from score sc
                      join teaching_task t on sc.task_id = t.id where t.teacher_id = #{teacherId} and sc.status = 1) as avgScore,
                   (select ifnull(round(sum(case when sc.total_score >= 60 then 1 else 0 end) * 100 / count(*), 1), 0)
                      from score sc join teaching_task t on sc.task_id = t.id
                      where t.teacher_id = #{teacherId} and sc.status = 1) as passRate
            """)
    Map<String, Object> teacherSummary(Long teacherId);

    /** 教师各教学任务平均分 */
    @Select("""
            select c.course_name as courseName, cl.class_name as className,
                   round(avg(sc.total_score), 1) as avgScore
            from score sc
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            join clazz cl on t.clazz_id = cl.id
            where sc.status = 1 and t.teacher_id = #{teacherId}
            group by t.id, c.course_name, cl.class_name
            order by avgScore desc
            limit 8
            """)
    List<Map<String, Object>> teacherCourseAvg(Long teacherId);

    /** 学生本学期成绩明细（用于图表） */
    @Select("""
            select c.course_name as courseName, sc.total_score as totalScore
            from score sc
            join teaching_task t on sc.task_id = t.id
            join course c on t.course_id = c.id
            where sc.student_id = #{studentId} and sc.status = 1
              and t.semester_id = #{semesterId}
            order by sc.total_score desc
            """)
    List<Map<String, Object>> studentCourseScore(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);

    /** 应录成绩总条数（学生数 × 教学任务数） */
    @Select("""
            select ifnull(count(*), 0) from teaching_task t join student s on s.clazz_id = t.clazz_id
            where (#{semesterId} is null or t.semester_id = #{semesterId})
            """)
    long expectedRecords(@Param("semesterId") Long semesterId);

    @Select("""
            select count(*) from score sc join teaching_task t on sc.task_id = t.id
            where sc.status = 1 and (#{semesterId} is null or t.semester_id = #{semesterId})
            """)
    long submittedRecords(@Param("semesterId") Long semesterId);
}
