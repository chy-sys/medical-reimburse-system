// com.wzxy.medical_backend.entity.SysDepartment
package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_department")
public class SysDepartment {
    @TableId(type = IdType.AUTO)
    private Integer deptId;
    private String deptCode;
    private String deptName;
    private Integer orgId;
    private Integer sort;
    private Integer status;
}