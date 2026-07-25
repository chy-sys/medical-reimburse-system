package com.wzxy.medical_backend.utils;

import com.wzxy.medical_backend.entity.SysUser;

/**
 * 用户上下文工具类
 * 基于ThreadLocal实现，存储当前登录用户信息
 */
public class UserContextUtil {
    // ThreadLocal：每个线程独立存储，线程安全
    private static final ThreadLocal<SysUser> USER_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 设置当前登录用户
     */
    public static void setUser(SysUser user) {
        USER_THREAD_LOCAL.set(user);
    }

    /**
     * 获取当前登录用户
     */
    public static SysUser getUser() {
        return USER_THREAD_LOCAL.get();
    }

    /**
     * 获取当前登录用户名
     */
    public static String getUsername() {
        SysUser user = getUser();
        return user == null ? null : user.getUsername();
    }

    /**
     * 获取当前登录用户ID
     */
    public static Integer getUserId() {
        SysUser user = getUser();
        return user == null ? null : user.getUserId();
    }

    /**
     * 清除用户信息（请求结束时必须调用，防止内存泄漏）
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}