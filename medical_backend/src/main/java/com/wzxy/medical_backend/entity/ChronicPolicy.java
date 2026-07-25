package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("chronic_policy")
public class ChronicPolicy {
    @TableId(type = IdType.AUTO)
    private Integer policyId;
    private String policyYear;
    private BigDecimal capLine;
    private BigDecimal reimburseRatio;
}