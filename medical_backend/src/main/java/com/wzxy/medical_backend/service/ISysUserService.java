package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.vo.SysUserVO;

import java.util.Map;

public interface ISysUserService {


    Result<Map<String, Object>> login(SysUser sysUser);

    /**
     * 修改个人登录密码
     * @param oldPassword 原密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    Result<?> updatePassword(String oldPassword, String newPassword);

    /**
     * 管理员重置用户密码（默认重置为123456）
     * @param userId 被重置用户ID
     * @return 操作结果
     */
    Result<?> resetPassword(Integer userId);

    /**
     * 分页查询用户列表（关联角色名称）
     */
    Result<Page<SysUserVO>> getUserPage(Integer pageNum, Integer pageSize, String username, String realName);

    /**
     * 新增用户
     */
    Result<?> addUser(SysUser user);

    /**
     * 修改用户
     */
    Result<?> updateUser(SysUser user);

    /**
     * 删除用户
     */
    Result<?> deleteUser(Integer userId);

    /**
     * 修改用户状态
     */
    Result<?> updateUserStatus(Integer userId, Integer status);

    /**
     * 分配用户角色
     */
    Result<?> assignUserRole(Integer userId, Integer roleId);

}
