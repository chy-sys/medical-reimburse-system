package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("participation_payment")
public class ParticipationPayment {
    @TableId(type = IdType.AUTO)
    private Integer payId;
    private String medicalCardNo;
    private BigDecimal payAmount;
    private String payYear;
    private LocalDateTime payTime;
    private Integer operatorId;
}