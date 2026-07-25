package com.wzxy.medical_backend.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
@Data
@TableName("sys_agency")
public class SysAgency {
    @TableId(type = IdType.AUTO)
    private Integer agencyId;
    private String agencyCode;    //经办点编码
    private String agencyName;    //经办点名称
    private String areaCode;      //所属区域编码
}