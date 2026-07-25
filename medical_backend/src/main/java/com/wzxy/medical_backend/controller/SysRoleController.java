package com.wzxy.medical_backend.controller;

import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysRole;
import com.wzxy.medical_backend.service.ISysRoleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Resource
    private ISysRoleService sysRoleService;

    /**
     * 查询所有角色列表
     */
    @GetMapping("/list")
    @RequiresPermissions("sys:role:list")
    public Result<List<SysRole>> listAllRoles() {
        return sysRoleService.listAllRoles();
    }

    /**
     * 根据ID查询角色详情
     */
    @GetMapping("/{roleId}")
    @RequiresPermissions("sys:role:query")
    public Result<SysRole> getRoleById(@PathVariable Integer roleId) {
        SysRole role = sysRoleService.getById(roleId);
        return Result.success(role);
    }

    /**
     * 新增角色
     */
    @PostMapping
    @RequiresPermissions("sys:role:add")
    public Result<?> addRole(@RequestBody SysRole role) {
        return sysRoleService.addRole(role);
    }

    /**
     * 修改角色
     */
    @PutMapping
    @RequiresPermissions("sys:role:edit")
    public Result<?> updateRole(@RequestBody SysRole role) {
        return sysRoleService.updateRole(role);
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{roleId}")
    @RequiresPermissions("sys:role:delete")
    public Result<?> deleteRole(@PathVariable Integer roleId) {
        return sysRoleService.deleteRole(roleId);
    }

    /**
     * 根据角色ID查询拥有的菜单ID列表
     */
    @GetMapping("/menuIds/{roleId}")
    @RequiresPermissions("sys:role:perm")
    public Result<List<Integer>> getMenuIdsByRoleId(@PathVariable Integer roleId) {
        return sysRoleService.getMenuIdsByRoleId(roleId);
    }

    /**
     * 角色分配菜单权限
     */
    @PutMapping("/assignMenu/{roleId}")
    @RequiresPermissions("sys:role:perm")
    public Result<?> assignMenu(@PathVariable Integer roleId,@RequestBody List<Integer> menuIds){
        return sysRoleService.assignMenu(roleId,menuIds);
    }

}