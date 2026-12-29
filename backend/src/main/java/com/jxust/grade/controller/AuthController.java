package com.jxust.grade.controller;

import com.jxust.grade.common.Result;
import com.jxust.grade.dto.LoginDTO;
import com.jxust.grade.dto.PasswordDTO;
import com.jxust.grade.security.AuthContext;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.vo.LoginVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 登录，返回 JWT 令牌 */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/me")
    public Result<LoginUser> me() {
        return Result.ok(AuthContext.current());
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid PasswordDTO dto) {
        authService.changePassword(AuthContext.currentUserId(), dto);
        return Result.ok("密码修改成功", null);
    }

    /** 退出登录（前端清除令牌即可，接口用于记录日志） */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok("已退出登录", null);
    }
}
