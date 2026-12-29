package com.jxust.grade.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录用户上下文对象：由 JWT 解析得到，role 取值 ADMIN / TEACHER / STUDENT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long refId;
}
