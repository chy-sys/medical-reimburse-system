package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ParticipationPayment;
import com.wzxy.medical_backend.vo.ParticipationPaymentVO;

public interface IParticipationPaymentService extends IService<ParticipationPayment> {
    Result<Page<ParticipationPaymentVO>> getPaymentPage(Integer pageNum, Integer pageSize, String medicalCardNo, String payYear);
    Result<?> addPayment(ParticipationPayment payment);
    Result<?> deletePayment(Integer payId);
    Result<Boolean> checkParticipated(String medicalCardNo);
}
