package com.edu.common;

/**
 * 用户上下文，用于存储当前登录用户信息（基于ThreadLocal）
 */
public class UserContext {
    private static final ThreadLocal<UserInfo> context = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void set(UserInfo user) {
        context.set(user);
    }

    /**
     * 获取当前用户
     */
    public static UserInfo get() {
        return context.get();
    }

    /**
     * 获取当前用户ID
     */
    public static Long getUserId() {
        UserInfo user = context.get();
        return user != null ? user.getUserId() : null;
    }

    /**
     * 获取当前用户角色
     */
    public static String getRole() {
        UserInfo user = context.get();
        return user != null ? user.getRole() : null;
    }

    /**
     * 清除当前用户
     */
    public static void clear() {
        context.remove();
    }

    /**
     * 用户信息内部类
     */
    public static class UserInfo {
        private Long userId;
        private String username;
        private String role;

        public UserInfo(Long userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}