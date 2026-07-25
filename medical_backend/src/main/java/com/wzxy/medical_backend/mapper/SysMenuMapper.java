package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysMenuMapper extends BaseMapper<SysMenu> {
    /**
     * 根据角色ID查询对应的菜单ID列表
     */
    @Select("SELECT menu_id FROM sys_role_menu WHERE role_id = #{roleId}")
    List<Integer> selectMenuIdsByRoleId(@Param("roleId") Integer roleId);


    /**
     * 根据角色ID查询对应的权限标识列表（去重）
     */
    @Select("SELECT DISTINCT m.perms FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.menu_id = rm.menu_id " +
            "WHERE rm.role_id = #{roleId} AND m.perms != '' AND m.status = 1")
    List<String> selectPermsByRoleId(@Param("roleId") Integer roleId);

    /**
     * 查询所有权限标识（管理员用）
     */
    @Select("SELECT DISTINCT perms FROM sys_menu WHERE perms != '' AND status = 1")
    List<String> selectAllPerms();

}
