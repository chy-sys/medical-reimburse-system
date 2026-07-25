package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysRole;
import com.wzxy.medical_backend.entity.SysRoleMenu;
import com.wzxy.medical_backend.mapper.SysMenuMapper;
import com.wzxy.medical_backend.mapper.SysRoleMapper;
import com.wzxy.medical_backend.mapper.SysRoleMenuMapper;
import com.wzxy.medical_backend.service.ISysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Resource
    private SysMenuMapper sysMenuMapper;

    @Override
    public Result<List<SysRole>> listAllRoles() {
        List<SysRole> roleList = this.list();
        return Result.success(roleList);
    }

    @Override
    public Result<?> addRole(SysRole role) {
        // 校验角色编码是否唯一
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, role.getRoleCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("角色编码已存在");
        }
        boolean success = this.save(role);
        return success ? Result.success(null) : Result.fail("新增角色失败");
    }

    @Override
    public Result<?> updateRole(SysRole role) {
        // 校验角色编码是否唯一（排除自身）
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, role.getRoleCode())
                .ne(SysRole::getRoleId, role.getRoleId());
        if (this.count(wrapper) > 0) {
            return Result.fail("角色编码已存在");
        }
        boolean success = this.updateById(role);
        return success ? Result.success(null) : Result.fail("修改角色失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteRole(Integer roleId) {
        // 1. 删除角色-菜单关联关系
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 2. 删除角色本身
        boolean success = this.removeById(roleId);
        return success ? Result.success(null) : Result.fail("删除角色失败");
    }

    @Override
    public Result<List<Integer>> getMenuIdsByRoleId(Integer roleId) {
        List<Integer> menuIds = sysMenuMapper.selectMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }


    // SysRoleServiceImpl类追加实现
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> assignMenu(Integer roleId, List<Integer> menuIds) {
        // 1.先删除该角色原有所有菜单权限
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 2.批量新增新的权限
        for(Integer mid : menuIds){
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(mid);
            sysRoleMenuMapper.insert(rm);
        }
        return Result.success(null);
    }


}