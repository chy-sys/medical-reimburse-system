package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.SysUser;
import lombok.Data;

/**
 * 用户VO（返回前端，包含角色名称）
 */
@Data
public class SysUserVO extends SysUser {
    // 角色名称
    private String roleName;
}