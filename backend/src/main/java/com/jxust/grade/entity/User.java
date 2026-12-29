package com.jxust.grade.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户（登录账号），role 分为 ADMIN / TEACHER / STUDENT
 */
@Data
public class User {

    private Long id;
    private String username;
    private String password;
    private String realName;
    private String role;
    /** 关联的学生ID或教师ID，管理员为空 */
    private Long refId;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
