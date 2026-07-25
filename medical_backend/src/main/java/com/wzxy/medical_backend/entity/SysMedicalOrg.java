package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_medical_org")
public class SysMedicalOrg {
    @TableId(type = IdType.AUTO)
    private Integer orgId;
    private String orgCode;
    private String orgName;
    private String areaCode;
}