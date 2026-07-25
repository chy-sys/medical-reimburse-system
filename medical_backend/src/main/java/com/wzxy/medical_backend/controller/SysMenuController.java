package com.wzxy.medical_backend.controller;

import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysMenu;
import com.wzxy.medical_backend.service.ISysMenuService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class SysMenuController {
    @Resource
    private ISysMenuService sysMenuService;

    // 查询树形菜单（仅管理员可查看全部菜单）
    @GetMapping("/tree")
    @RequiresPermissions("sys:menu:list")
    public Result<List<SysMenu>> getMenuTree() {
        return sysMenuService.getMenuTree();
    }

    // 新增菜单
    @PostMapping
    @RequiresPermissions("sys:menu:add")
    public Result<?> addMenu(@RequestBody SysMenu menu) {
        return sysMenuService.addMenu(menu);
    }

    // 修改菜单
    @PutMapping
    @RequiresPermissions("sys:menu:edit")
    public Result<?> updateMenu(@RequestBody SysMenu menu) {
        return sysMenuService.updateMenu(menu);
    }

    // 删除菜单
    @DeleteMapping("/{menuId}")
    @RequiresPermissions("sys:menu:delete")
    public Result<?> deleteMenu(@PathVariable Integer menuId) {
        return sysMenuService.deleteMenu(menuId);
    }
    /**
     * 获取当前登录用户的菜单树（无需权限注解，所有登录用户都能访问）
     */
    @GetMapping("/current")
    public Result<List<SysMenu>> getCurrentUserMenuTree() {
        return sysMenuService.getCurrentUserMenuTree();
    }

    /**
     * 获取当前登录用户的权限标识列表（无需权限注解）
     */
    @GetMapping("/perms")
    public Result<List<String>> getCurrentUserPerms() {
        return sysMenuService.getCurrentUserPerms();
    }
}