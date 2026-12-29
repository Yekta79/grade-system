package com.jxust.grade.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生信息
 */
@Data
public class Student {

    private Long id;

    @NotBlank(message = "学号不能为空")
    private String studentNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    private String gender;

    @NotNull(message = "所属班级不能为空")
    private Long clazzId;

    private Integer enrollYear;
    private LocalDate birthday;
    private String phone;
    private String email;
    /** 在读 / 休学 / 毕业 */
    private String status;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String className;
    private String majorName;
    private String deptName;
}
