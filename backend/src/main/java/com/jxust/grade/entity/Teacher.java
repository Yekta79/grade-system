package com.jxust.grade.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师信息
 */
@Data
public class Teacher {

    private Long id;

    @NotBlank(message = "工号不能为空")
    private String teacherNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;
    /** 教授 / 副教授 / 讲师 / 助教 */
    private String title;
    private Long deptId;
    private String phone;
    private String email;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String deptName;
}
