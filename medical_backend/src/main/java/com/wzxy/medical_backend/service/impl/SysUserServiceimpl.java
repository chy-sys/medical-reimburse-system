package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysRole;
import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.mapper.SysRoleMapper;
import com.wzxy.medical_backend.mapper.SysUserMapper;
import com.wzxy.medical_backend.service.ISysUserService;
import com.wzxy.medical_backend.utils.JwtUtil;
import com.wzxy.medical_backend.utils.PasswordEncoderUtil;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.SysUserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class SysUserServiceimpl implements ISysUserService {
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;

    @Override
    public Result<Map<String, Object>> login(SysUser sysuser) {
        // 1. 根据用户名查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, sysuser.getUsername());
        SysUser user = sysUserMapper.selectOne(wrapper);

        // 2. 判断用户是否存在
        if (user == null) {
            return Result.fail("账号不存在");
        }

        // 3. 判断密码是否正确
        // 从传入的 sysuser 对象里获取前端传来的密码，去和数据库里的 user 比对
        if (!PasswordEncoderUtil.matches(sysuser.getPassword(), user.getPassword())) {
            return Result.fail("密码错误");
        }

        // 4. 判断用户是否被禁用
        if (user.getStatus() == 0) {
            return Result.fail("账号已被禁用");
        }


        // 5. 生成JWT令牌
        String token = JwtUtil.generateToken(user.getUsername());

        // 6. 构建返回数据（不返回密码，保护用户隐私）
        Map<String, Object> resultMap = new HashMap<>();
        user.setPassword(null); // 清除密码字段
        resultMap.put("user", user);
        resultMap.put("token", token);

        // 7. 登录成功
        return Result.success(resultMap);
    }


    // 新增：修改个人密码
    @Override
    public Result<?> updatePassword(String oldPassword, String newPassword) {
        SysUser currentUser = UserContextUtil.getUser();
        if (currentUser == null) {
            return Result.fail("用户未登录，请重新登录");
        }

        // 查询用户完整信息（包含加密密码）
        SysUser user = sysUserMapper.selectById(currentUser.getUserId());
        if (user == null) {
            return Result.fail("用户不存在");
        }

        // 验证原密码
        if (!PasswordEncoderUtil.matches(oldPassword, user.getPassword())) {
            return Result.fail("原密码错误，请重新输入");
        }

        // 加密新密码并更新
        String encodedNewPassword = PasswordEncoderUtil.encode(newPassword);
        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getUserId, currentUser.getUserId())
                .set(SysUser::getPassword, encodedNewPassword);

        int rows = sysUserMapper.update(null, updateWrapper);
        return rows > 0 ? Result.success(null) : Result.fail("密码修改失败，请稍后重试");
    }

    // 新增：管理员重置密码
    @Override
    public Result<?> resetPassword(Integer userId) {
        SysUser currentUser = UserContextUtil.getUser();
        if (currentUser == null) {
            return Result.fail("用户未登录，请重新登录");
        }

        // 权限校验：仅系统管理员（role_id=1）可执行
        if (currentUser.getRoleId() != 1) {
            return Result.fail("无权限执行此操作");
        }

        // 校验被重置用户是否存在
        SysUser targetUser = sysUserMapper.selectById(userId);
        if (targetUser == null) {
            return Result.fail("目标用户不存在");
        }

        // 重置为默认密码123456（加密后存储）
        String defaultPassword = PasswordEncoderUtil.encode("123456");
        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getUserId, userId)
                .set(SysUser::getPassword, defaultPassword);

        int rows = sysUserMapper.update(null, updateWrapper);
        return rows > 0 ? Result.success(null) : Result.fail("密码重置失败，请稍后重试");
    }



    /**
     * 权限校验：仅系统管理员可操作
     */
    private boolean isAdmin() {
        SysUser currentUser = UserContextUtil.getUser();
        return currentUser != null && currentUser.getRoleId() == 1;
    }

    @Override
    public Result<Page<SysUserVO>> getUserPage(Integer pageNum, Integer pageSize, String username, String realName) {
        // 权限校验
        if (!isAdmin()) {
            return Result.fail("无权限访问用户列表");
        }
        // 分页查询
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null, SysUser::getUsername, username)
                .like(realName != null, SysUser::getRealName, realName)
                .orderByDesc(SysUser::getUserId);
        Page<SysUser> userPage = sysUserMapper.selectPage(page, wrapper);

        // 关联角色名称
        List<SysUserVO> voList = userPage.getRecords().stream().map(user -> {
            SysUserVO vo = new SysUserVO();
            BeanUtils.copyProperties(user, vo);
            // 查询角色名称
            SysRole role = sysRoleMapper.selectById(user.getRoleId());
            vo.setRoleName(role != null ? role.getRoleName() : "未知角色");
            return vo;
        }).collect(Collectors.toList());

        Page<SysUserVO> voPage = new Page<>();
        BeanUtils.copyProperties(userPage, voPage);
        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    @Override
    public Result<?> addUser(SysUser user) {
        if (!isAdmin()) {
            return Result.fail("无权限新增用户");
        }
        // 校验用户名唯一
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (sysUserMapper.selectCount(wrapper) > 0) {
            return Result.fail("用户名已存在");
        }
        // 默认密码123456加密
        user.setPassword(PasswordEncoderUtil.encode("123456"));
        // 默认启用
        user.setStatus(1);
        boolean success = sysUserMapper.insert(user) > 0;
        return success ? Result.success(null) : Result.fail("新增用户失败");
    }

    @Override
    public Result<?> updateUser(SysUser user) {
        if (!isAdmin()) {
            return Result.fail("无权限修改用户");
        }
        // 校验用户名唯一（排除自身）
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername())
                .ne(SysUser::getUserId, user.getUserId());
        if (sysUserMapper.selectCount(wrapper) > 0) {
            return Result.fail("用户名已存在");
        }
        // 禁止修改密码
        user.setPassword(null);
        boolean success = sysUserMapper.updateById(user) > 0;
        return success ? Result.success(null) : Result.fail("修改用户失败");
    }

    @Override
    public Result<?> deleteUser(Integer userId) {
        if (!isAdmin()) {
            return Result.fail("无权限删除用户");
        }
        // 禁止删除自己
        SysUser currentUser = UserContextUtil.getUser();
        if (currentUser.getUserId().equals(userId)) {
            return Result.fail("不能删除当前登录用户");
        }
        boolean success = sysUserMapper.deleteById(userId) > 0;
        return success ? Result.success(null) : Result.fail("删除用户失败");
    }

    @Override
    public Result<?> updateUserStatus(Integer userId, Integer status) {
        if (!isAdmin()) {
            return Result.fail("无权限修改用户状态");
        }
        // 禁止禁用自己
        SysUser currentUser = UserContextUtil.getUser();
        if (currentUser.getUserId().equals(userId) && status == 0) {
            return Result.fail("不能禁用当前登录用户");
        }
        LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysUser::getUserId, userId).set(SysUser::getStatus, status);
        boolean success = sysUserMapper.update(null, wrapper) > 0;
        return success ? Result.success(null) : Result.fail("状态修改失败");
    }

    @Override
    public Result<?> assignUserRole(Integer userId, Integer roleId) {
        if (!isAdmin()) {
            return Result.fail("无权限分配角色");
        }
        // 校验角色存在
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            return Result.fail("角色不存在");
        }
        LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysUser::getUserId, userId).set(SysUser::getRoleId, roleId);
        boolean success = sysUserMapper.update(null, wrapper) > 0;
        return success ? Result.success(null) : Result.fail("角色分配失败");
    }
}
