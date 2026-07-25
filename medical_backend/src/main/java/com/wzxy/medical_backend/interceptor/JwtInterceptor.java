package com.wzxy.medical_backend.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.mapper.SysMenuMapper;
import com.wzxy.medical_backend.mapper.SysUserMapper;
import com.wzxy.medical_backend.utils.JwtUtil;
import com.wzxy.medical_backend.utils.UserContextUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * JWT令牌拦截器
 * 功能：验证请求头中的token，拦截未登录请求
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private SysUserMapper sysUserMapper;


    @Resource
    private SysMenuMapper sysMenuMapper;


    // JSON序列化工具
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 请求处理前执行（核心鉴权逻辑）
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 放行所有OPTIONS预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            // 给OPTIONS请求也添加CORS头
            response.setHeader("Access-Control-Allow-Origin", "http://localhost:8081");
            response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            response.setStatus(HttpServletResponse.SC_OK); // 返回200状态码
            return true;
        }


        // 1. 从请求头中获取token（支持标准Bearer格式）
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉"Bearer "前缀
        }

        // 2. 验证token是否存在且有效
        if (token == null || !JwtUtil.validateToken(token)) {
            // 返回401未授权
            writeErrorResponse(response, "未登录或token已过期，请重新登录");
            return false;
        }

        // 3. 从token中解析用户名
        String username = JwtUtil.getUsernameFromToken(token);

        // 4. 查询用户信息，存入ThreadLocal上下文
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = sysUserMapper.selectOne(wrapper);

        if (user == null) {
            writeErrorResponse(response, "用户不存在");
            return false;
        }

        // 清除密码，保护隐私
        user.setPassword(null);
        UserContextUtil.setUser(user);

        // ==================== 新增：接口权限校验 ====================
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            RequiresPermissions permAnnotation = handlerMethod.getMethodAnnotation(RequiresPermissions.class);

            // 如果接口标记了权限注解，则进行校验
            if (permAnnotation != null) {
                String requiredPerm = permAnnotation.value();
                List<String> userPerms = sysMenuMapper.selectPermsByRoleId(user.getRoleId());

                // 无权限则返回403
                if (!userPerms.contains(requiredPerm)) {
                    writeForbiddenResponse(response, "无权限访问该接口");
                    return false;
                }
            }
        }

        // 5. 放行请求
        return true;
    }

    /**
     * 请求处理完成后执行（清除ThreadLocal，防止内存泄漏）
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserContextUtil.clear();
    }

    /**
     * 向客户端写入错误响应
     */
    private void writeErrorResponse(HttpServletResponse response, String msg) throws IOException {

        // ✅ 新增：添加CORS响应头（必须在写内容之前）
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:8081");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");

        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401状态码
        Result<?> result = Result.fail(msg);
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(result));
    }

    // 新增：403无权限响应方法
    private void writeForbiddenResponse(HttpServletResponse response, String msg) throws IOException {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:8081");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403状态码
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(Result.fail(msg)));
    }
}