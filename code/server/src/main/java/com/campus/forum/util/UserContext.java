package com.campus.forum.util;

/**
 * 用户上下文工具类
 * 使用ThreadLocal存储当前请求的用户信息
 */
public class UserContext {
    
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> usernameHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> userTypeHolder = new ThreadLocal<>();
    
    /**
     * 设置用户ID
     */
    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }
    
    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return userIdHolder.get();
    }
    
    /**
     * 设置用户名
     */
    public static void setUsername(String username) {
        usernameHolder.set(username);
    }
    
    /**
     * 获取用户名
     */
    public static String getUsername() {
        return usernameHolder.get();
    }
    
    /**
     * 设置用户类型
     */
    public static void setUserType(String userType) {
        userTypeHolder.set(userType);
    }
    
    /**
     * 获取用户类型
     */
    public static String getUserType() {
        return userTypeHolder.get();
    }
    
    /**
     * 清除所有用户信息（在请求结束后调用）
     */
    public static void clear() {
        userIdHolder.remove();
        usernameHolder.remove();
        userTypeHolder.remove();
    }
}
