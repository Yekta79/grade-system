package com.jxust.grade.service;

import com.jxust.grade.common.BusinessException;
import com.jxust.grade.dto.LoginDTO;
import com.jxust.grade.dto.PasswordDTO;
import com.jxust.grade.entity.User;
import com.jxust.grade.mapper.UserMapper;
import com.jxust.grade.security.JwtUtil;
import com.jxust.grade.security.LoginUser;
import com.jxust.grade.security.PasswordUtil;
import com.jxust.grade.vo.LoginVO;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * 认证业务：登录、修改密码、账号初始化
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public LoginVO login(LoginDTO dto) {
        User user = userMapper.findByUsername(dto.getUsername().trim());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!PasswordUtil.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被停用，请联系管理员");
        }
        userMapper.updateLastLogin(user.getId());

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(),
                user.getRealName(), user.getRole(), user.getRefId());
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.createToken(loginUser));
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setRefId(user.getRefId());
        return vo;
    }

    public void changePassword(Long userId, PasswordDTO dto) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordUtil.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        userMapper.updatePassword(userId, PasswordUtil.encode(dto.getNewPassword(), randomSalt()));
    }

    /** 新增学生/教师时同步创建登录账号，初始密码为 123456 */
    public void createAccount(String username, String realName, String role, Long refId) {
        if (userMapper.countByUsername(username) > 0) {
            return;
        }
        User user = new User();
        user.setUsername(username);
        user.setRealName(realName);
        user.setRole(role);
        user.setRefId(refId);
        user.setPassword(PasswordUtil.encode("123456", randomSalt()));
        userMapper.insert(user);
    }

    public void deleteAccount(String role, Long refId) {
        userMapper.deleteByRef(role, refId);
    }

    public void resetPassword(Long userId) {
        userMapper.updatePassword(userId, PasswordUtil.encode("123456", randomSalt()));
    }

    private String randomSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
}
