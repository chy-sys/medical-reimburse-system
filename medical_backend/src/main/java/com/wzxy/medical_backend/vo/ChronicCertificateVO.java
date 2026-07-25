package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.ChronicCertificate;
import lombok.Data;

@Data
public class ChronicCertificateVO extends ChronicCertificate {
    private String name;              // 患者姓名
    private String diseaseName;       // 慢病类型名称
    private String diseaseCode;       // 慢病编码
    private String idCard;            // 身份证号
    private String genderName;        // 性别
    private String familyCode;        // 家庭编号
    private String householderName;   // 户主姓名
    private String areaName;          // 所属区域
    private String operatorName;      // 经办人姓名
    private String statusName;        // 证件状态名称
}