package com.jxust.grade.security;

import com.jxust.grade.common.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

/**
 * 登录与权限拦截器：校验 Token，并按 @RequireRole 注解做角色鉴权
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = request.getHeader("Authorization");
        if (token == null || token.isBlank()) {
            throw new BusinessException(401, "请先登录");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        LoginUser user = jwtUtil.parse(token);
        AuthContext.set(user);

        if (handler instanceof HandlerMethod method) {
            RequireRole anno = method.getMethodAnnotation(RequireRole.class);
            if (anno == null) {
                anno = method.getBeanType().getAnnotation(RequireRole.class);
            }
            if (anno != null) {
                List<String> roles = Arrays.asList(anno.value());
                if (!roles.contains(user.getRole())) {
                    throw new BusinessException(403, "无权访问该功能");
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        AuthContext.clear();
    }
}
