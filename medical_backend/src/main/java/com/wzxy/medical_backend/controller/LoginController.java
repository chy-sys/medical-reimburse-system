package com.wzxy.medical_backend.controller;

import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.dto.PasswordDTO;
import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.service.ISysUserService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Map;

/**
 * 登录控制器
 */
@RestController
@RequestMapping("/api")
public class LoginController {

    @Resource
    private ISysUserService sysUserService;

    /**
     * 登录接口
     * @param user 前端传入账号密码
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody SysUser user) {
        return sysUserService.login(user);
    }

    /**
     * 获取当前登录用户信息接口
     * 必须携带token才能访问
     */
    @GetMapping("/user/info")
    public Result<SysUser> getCurrentUser() {
        // 直接从ThreadLocal获取，不需要再查数据库
        SysUser currentUser = UserContextUtil.getUser();
        return Result.success(currentUser);
    }

    /**
     * 退出登录接口
     * 前端只需要清除本地存储的token即可
     */
    @PostMapping("/logout")
    public Result<?> logout() {
        // 后端不需要做任何操作（JWT是无状态的）
        return Result.success(null);
    }

    // 新增：修改个人密码接口
    @PostMapping("/user/updatePassword")
    public Result<?> updatePassword(@Valid @RequestBody PasswordDTO passwordDTO) {
        return sysUserService.updatePassword(passwordDTO.getOldPassword(), passwordDTO.getNewPassword());
    }

    // 新增：管理员重置用户密码接口
    @PostMapping("/user/resetPassword/{userId}")
    public Result<?> resetPassword(@PathVariable Integer userId) {
        return sysUserService.resetPassword(userId);
    }
}