package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_chronic_disease")
public class SysChronicDisease {
    @TableId(type = IdType.AUTO)
    private Integer diseaseId;
    private String diseaseCode;    // 慢病编码
    private String diseaseName;    // 慢病名称
}