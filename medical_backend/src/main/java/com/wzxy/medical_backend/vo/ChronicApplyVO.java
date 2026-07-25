// com.wzxy.medical_backend.vo.ChronicApplyVO
package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.ChronicApply;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ChronicApplyVO extends ChronicApply {
    private String name;              // 患者姓名
    private String certificateNo;     // 慢病证号
    private String diseaseName;       // 慢病名称
    private String policyYear;        // 政策年度
    private BigDecimal capLine;       // 报销封顶线
    private BigDecimal reimburseRatio; // 报销比例
    private String auditStatusName;   // 审核状态名称
}