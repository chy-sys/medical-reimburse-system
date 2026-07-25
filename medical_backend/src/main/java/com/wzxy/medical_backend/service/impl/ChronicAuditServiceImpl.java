// com.wzxy.medical_backend.service.impl.ChronicAuditServiceImpl
package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.entity.ChronicAudit;
import com.wzxy.medical_backend.mapper.ChronicApplyMapper;
import com.wzxy.medical_backend.mapper.ChronicAuditMapper;
import com.wzxy.medical_backend.service.IChronicAuditService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.ChronicAuditVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChronicAuditServiceImpl extends ServiceImpl<ChronicAuditMapper, ChronicAudit> implements IChronicAuditService {
    @Resource
    private ChronicAuditMapper auditMapper;
    @Resource
    private ChronicApplyMapper applyMapper;

    @Override
    public Result<List<ChronicAuditVO>> getAuditHistoryByApplyId(Integer applyId) {
        List<ChronicAuditVO> list = auditMapper.selectAuditHistoryByApplyId(applyId);
        return Result.success(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> auditApply(ChronicAudit audit) {
        // 1. 校验申请记录是否存在
        ChronicApply apply = applyMapper.selectById(audit.getApplyId());
        if (apply == null) {
            return Result.fail("申请记录不存在");
        }

        // 2. 校验申请状态是否为待审核
        if (apply.getAuditStatus() != 0) {
            return Result.fail("该申请已审核，无法重复审核");
        }

        // 3. 校验审核结果是否合法
        if (audit.getAuditResult() != 1 && audit.getAuditResult() != 2) {
            return Result.fail("审核结果只能是1(通过)或2(驳回)");
        }

        // 4. 自动填充审核信息
        audit.setAuditTime(LocalDateTime.now());
        audit.setAuditorId(UserContextUtil.getUserId());

        // 5. 保存审核记录
        boolean save = this.save(audit);
        if (!save) {
            return Result.fail("保存审核记录失败");
        }

        // 6. 更新申请的审核状态
        apply.setAuditStatus(audit.getAuditResult());
        boolean update = applyMapper.updateById(apply) > 0;
        return update ? Result.success(null) : Result.fail("更新申请状态失败");
    }
}