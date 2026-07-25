// com.wzxy.medical_backend.vo.ChronicAuditVO
package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.ChronicAudit;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChronicAuditVO extends ChronicAudit {
    private String auditorName;       // 审核人姓名
    private String applyNo;           // 申请单号
    private String medicalCardNo;     // 农合证号
    private String name;              // 患者姓名
    private String auditResultName;   // 审核结果名称
}