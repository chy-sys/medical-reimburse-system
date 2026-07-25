package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysMenu;
import java.util.List;

public interface ISysMenuService extends IService<SysMenu> {
    // 获取树形菜单列表（前端侧边栏、菜单管理页面使用）
    Result<List<SysMenu>> getMenuTree();
    // 新增菜单
    Result<?> addMenu(SysMenu menu);
    // 修改菜单
    Result<?> updateMenu(SysMenu menu);
    // 删除菜单（递归删除子菜单+角色菜单关联）
    Result<?> deleteMenu(Integer menuId);


    // 新增：获取当前登录用户的菜单树
    Result<List<SysMenu>> getCurrentUserMenuTree();
    // 新增：获取当前登录用户的权限标识列表
    Result<List<String>> getCurrentUserPerms();
}