package com.example.mall.security;

/**
 * 当前请求登录用户上下文，基于 ThreadLocal。
 * 拦截器在 preHandle 中写入，afterCompletion 中清理，避免线程池复用导致串号。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser u = get();
        return u == null ? null : u.getUserId();
    }

    public static String getRole() {
        LoginUser u = get();
        return u == null ? null : u.getRole();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /** 登录用户信息 */
    public static class LoginUser {
        private final Long userId;
        private final String username;
        private final String role;

        public LoginUser(Long userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public Long getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
    }
}
