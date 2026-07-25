package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("chronic_certificate")
public class ChronicCertificate {
    @TableId(type = IdType.AUTO)
    private Integer certificateId;
    private String certificateNo;
    private String medicalCardNo;
    private Integer diseaseId;
    private LocalDate startTime;
    private LocalDate endTime;
    private Integer status;         // 证件状态：1有效 2过期 3注销
    private Integer operatorId;     // 经办人ID
    private LocalDateTime createTime; // 登记时间
}