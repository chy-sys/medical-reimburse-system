package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysRole;

import java.util.List;

public interface ISysRoleService extends IService<SysRole> {
    /**
     * 查询所有角色列表
     */
    Result<List<SysRole>> listAllRoles();

    /**
     * 新增角色
     */
    Result<?> addRole(SysRole role);

    /**
     * 修改角色
     */
    Result<?> updateRole(SysRole role);

    /**
     * 删除角色（同时删除角色-菜单关联）
     */
    Result<?> deleteRole(Integer roleId);

    /**
     * 根据角色ID查询拥有的菜单ID列表
     */
    Result<List<Integer>> getMenuIdsByRoleId(Integer roleId);

    // 在ISysRoleService接口追加方法
    /**
     * 给角色分配菜单权限
     * @param roleId 角色id
     * @param menuIds 选中菜单id集合
     */
    Result<?> assignMenu(Integer roleId, List<Integer> menuIds);


}