package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_area")
public class SysArea {
    @TableId(type = IdType.AUTO)
    private Integer areaId;
    private String areaCode;
    private String areaName;
    private String level; // 县/镇/村
    private String parentCode;
}