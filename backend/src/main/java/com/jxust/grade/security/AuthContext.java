package com.jxust.grade.security;

import com.jxust.grade.common.BusinessException;

/**
 * 基于 ThreadLocal 的登录态上下文，请求结束后由拦截器清理，避免线程复用导致的数据串号
 */
public final class AuthContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser current() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(401, "登录已失效，请重新登录");
        }
        return user;
    }

    public static Long currentUserId() {
        return current().getUserId();
    }

    public static String currentRole() {
        return current().getRole();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
