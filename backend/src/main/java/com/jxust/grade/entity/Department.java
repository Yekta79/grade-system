package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 院系
 */
@Data
public class Department {

    private Long id;
    private String deptCode;
    private String deptName;
    private String dean;
    private String phone;
    private LocalDateTime createTime;
}
