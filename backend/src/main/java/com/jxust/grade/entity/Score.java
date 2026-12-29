package com.jxust.grade.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩：以教学任务 + 学生为唯一业务组合
 */
@Data
public class Score {

    private Long id;
    private Long taskId;
    private Long studentId;
    private BigDecimal usualScore;
    private BigDecimal examScore;
    private BigDecimal totalScore;
    private BigDecimal gradePoint;
    /** 0 暂存 / 1 已提交（已提交后学生可见，教师不可修改） */
    private Integer status;
    private LocalDateTime submitTime;
    private LocalDateTime updateTime;

    /** 关联查询字段 */
    private String studentNo;
    private String studentName;
    private String className;
    private String courseName;
    private String courseCode;
    private String courseType;
    private BigDecimal credit;
    private String teacherName;
    private String semesterName;
    private Long semesterId;
}
