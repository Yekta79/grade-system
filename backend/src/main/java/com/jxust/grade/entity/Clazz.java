package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级，隶属于专业
 */
@Data
public class Clazz {

    private Long id;
    private String classCode;
    private String className;
    private Long majorId;
    private Integer gradeYear;
    private String counselor;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String majorName;
    private String deptName;
    private Integer studentCount;
}
