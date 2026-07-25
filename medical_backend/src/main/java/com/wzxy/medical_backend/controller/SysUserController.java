package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.service.ISysUserService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.SysUserVO;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

/**
 * 用户管理控制器（子阶段2新增）
 * 仅系统管理员可访问
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {
    @Resource
    private ISysUserService sysUserService;


    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    @RequiresPermissions("sys:user:list")
    public Result<Page<SysUserVO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName
    ) {
        return sysUserService.getUserPage(pageNum, pageSize, username, realName);
    }

    /**
     * 新增用户
     */
    @PostMapping
    @RequiresPermissions("sys:user:add")
    public Result<?> addUser(@RequestBody SysUser user) {
        return sysUserService.addUser(user);
    }

    /**
     * 修改用户
     */
    @PutMapping
    @RequiresPermissions("sys:user:edit")

    public Result<?> updateUser(@RequestBody SysUser user) {
        return sysUserService.updateUser(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    @RequiresPermissions("sys:user:delete")
    public Result<?> deleteUser(@PathVariable Integer userId) {
        return sysUserService.deleteUser(userId);
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/status/{userId}")
    @RequiresPermissions("sys:user:status")
    public Result<?> updateUserStatus(
            @PathVariable Integer userId,
            @RequestParam Integer status
    ) {
        return sysUserService.updateUserStatus(userId, status);
    }

    /**
     * 分配用户角色
     */
    @PutMapping("/assignRole/{userId}")
    @RequiresPermissions("sys:user:assign")
    public Result<?> assignUserRole(
            @PathVariable Integer userId,
            @RequestParam Integer roleId
    ) {
        return sysUserService.assignUserRole(userId, roleId);
    }



}