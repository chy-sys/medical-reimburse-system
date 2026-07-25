// com.wzxy.medical_backend.entity.ChronicApply
package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("chronic_apply")
public class ChronicApply {
    @TableId(type = IdType.AUTO)
    private Integer applyId;
    private String applyNo;          // 申请单号
    private String medicalCardNo;    // 农合证号
    private Integer certificateId;   // 慢病证ID
    private Integer policyId;        // 报销政策ID
    private BigDecimal totalCost;    // 总费用
    private BigDecimal reimburseAmount; // 报销金额
    private LocalDateTime applyTime; // 申请时间
    private Integer auditStatus;     // 审核状态：0待审核 1通过 2驳回
}