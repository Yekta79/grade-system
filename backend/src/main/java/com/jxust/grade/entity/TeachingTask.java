package com.jxust.grade.entity;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教学任务（开课记录）：某学期、某课程、某教师、某班级组成一条开课任务，
 * 成绩录入以教学任务为最小单位
 */
@Data
public class TeachingTask {

    private Long id;

    @NotNull(message = "学期不能为空")
    private Long semesterId;

    @NotNull(message = "课程不能为空")
    private Long courseId;

    @NotNull(message = "任课教师不能为空")
    private Long teacherId;

    @NotNull(message = "授课班级不能为空")
    private Long clazzId;

    private String classTime;
    private String classroom;
    private Integer status;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String semesterName;
    private String courseCode;
    private String courseName;
    private BigDecimal credit;
    private String teacherName;
    private String className;
    private Integer studentCount;
    private Integer submittedCount;
}
