// com.wzxy.medical_backend.entity.ChronicAudit
package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("chronic_audit")
public class ChronicAudit {
    @TableId(type = IdType.AUTO)
    private Integer auditId;
    private Integer applyId;         // 申请ID
    private Integer auditResult;     // 审核结果：1通过 2驳回
    private String auditOpinion;     // 审核意见
    private LocalDateTime auditTime; // 审核时间
    private Integer auditorId;       // 审核人ID
}