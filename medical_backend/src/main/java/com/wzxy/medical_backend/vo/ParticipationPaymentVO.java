package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.ParticipationPayment;
import lombok.Data;

@Data
public class ParticipationPaymentVO extends ParticipationPayment {
    private String name;
    private String realName;
}