package com.wzxy.medical_backend.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_user")
public class SysUser {
    // 主键自增
    @TableId(type = IdType.AUTO)
    private Integer userId;
    private String username;  // 登录账号
    private String password;  // 登录密码
    private String realName;  // 真实姓名
    private Integer roleId;   // 角色ID
    private Integer agencyId; // 经办点ID
    private Integer status;   // 状态 1启用 0禁用
}
