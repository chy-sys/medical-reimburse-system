package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.FamilyArchive;
import lombok.Data;

@Data
public class FamilyArchiveVO extends FamilyArchive {
    private String areaName;     // 所属区域名称
    private String operatorName; // 登记人姓名
}