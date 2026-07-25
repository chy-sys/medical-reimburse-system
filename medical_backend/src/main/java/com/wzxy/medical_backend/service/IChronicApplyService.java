// com.wzxy.medical_backend.service.IChronicApplyService
package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.vo.ChronicApplyVO;

import java.math.BigDecimal;

public interface IChronicApplyService extends IService<ChronicApply> {
    Result<Page<ChronicApplyVO>> getApplyPage(Integer pageNum, Integer pageSize, String medicalCardNo, Integer auditStatus);
    Result<ChronicApplyVO> getApplyDetailById(Integer applyId);
    Result<?> addApply(ChronicApply apply);
    Result<?> updateApply(ChronicApply apply);
    Result<?> deleteApply(Integer applyId);
    Result<?> calculateReimburseAmount(BigDecimal totalCost, Integer policyId);
}