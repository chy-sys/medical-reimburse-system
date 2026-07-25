package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("family_archive")
public class FamilyArchive {
    @TableId(type = IdType.AUTO)
    private Integer familyId;
    private String familyCode;    // 家庭编号
    private String householderName; // 户主姓名
    private Integer familyNum;   // 家庭人口数
    private String familyAddress; // 家庭住址
    private String areaCode;     // 所属村编码
    private Integer operatorId;  // 登记人ID
}