// com.wzxy.medical_backend.service.IChronicAuditService
package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicAudit;
import com.wzxy.medical_backend.vo.ChronicAuditVO;

import java.util.List;

public interface IChronicAuditService extends IService<ChronicAudit> {
    Result<List<ChronicAuditVO>> getAuditHistoryByApplyId(Integer applyId);
    Result<?> auditApply(ChronicAudit audit);
}