package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业，隶属于院系
 */
@Data
public class Major {

    private Long id;
    private String majorCode;
    private String majorName;
    private Long deptId;
    private String degree;
    private Integer duration;
    private LocalDateTime createTime;

    /** 关联查询字段 */
    private String deptName;
}
