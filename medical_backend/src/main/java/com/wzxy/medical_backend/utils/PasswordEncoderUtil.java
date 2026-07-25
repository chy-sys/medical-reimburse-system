package com.wzxy.medical_backend.utils;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码加密工具类
 * 基于BCrypt算法，不可逆加密，比MD5更安全
 */
public class PasswordEncoderUtil {
    /**
     * 加密密码
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    /**
     * 验证密码
     * @param rawPassword 明文密码
     * @param encodedPassword 加密后的密码
     * @return true匹配 false不匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return BCrypt.checkpw(rawPassword, encodedPassword);
    }
}