package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {
    /**
     * 根据角色ID删除角色-菜单关联关系
     */
    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Integer roleId);
}