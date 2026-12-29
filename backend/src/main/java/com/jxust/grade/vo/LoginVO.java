package com.jxust.grade.vo;

import lombok.Data;

/**
 * 登录成功后返回给前端的信息
 */
@Data
public class LoginVO {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String role;
    private Long refId;
}
