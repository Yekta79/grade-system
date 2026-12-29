package com.jxust.grade.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程
 */
@Data
public class Course {

    private Long id;

    @NotBlank(message = "课程号不能为空")
    private String courseCode;

    @NotBlank(message = "课程名称不能为空")
    private String courseName;

    private BigDecimal credit;
    private Integer hours;
    /** 必修 / 选修 / 实践 */
    private String courseType;
    private Long deptId;
    private Integer status;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String deptName;
}
