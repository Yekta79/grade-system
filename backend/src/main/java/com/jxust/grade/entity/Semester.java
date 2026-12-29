package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDate;

/**
 * 学期，isCurrent = 1 表示当前学期
 */
@Data
public class Semester {

    private Long id;
    private String semesterCode;
    private String semesterName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer isCurrent;
}
