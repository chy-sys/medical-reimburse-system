package com.wzxy.medical_backend.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

/**
 * JWT令牌工具类
 * 功能：生成令牌、验证令牌、解析令牌获取用户信息
 */
public class JwtUtil {
    // 密钥（建议生产环境配置在application.yml中，不要硬编码）
    private static final String SECRET_KEY = "medical_backend_2025_wzxy_java8_springboot276";
    // 令牌过期时间：7天（单位：毫秒）
    private static final long EXPIRE_TIME = 7 * 24 * 60 * 60 * 1000L;
    // 生成签名密钥
    private static final Key KEY = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    /**
     * 生成JWT令牌
     * @param username 登录用户名
     * @return 令牌字符串
     */
    public static String generateToken(String username) {
        return Jwts.builder()
                // 设置主体（用户名）
                .setSubject(username)
                // 设置签发时间
                .setIssuedAt(new Date())
                // 设置过期时间
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                // 签名算法和密钥
                .signWith(KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 验证JWT令牌是否有效
     * @param token 令牌字符串
     * @return true有效 false无效
     */
    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(KEY)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            // 令牌过期、签名错误、格式错误等都会抛出异常
            return false;
        }
    }

    /**
     * 从令牌中解析用户名
     * @param token 令牌字符串
     * @return 用户名
     */
    public static String getUsernameFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }
}