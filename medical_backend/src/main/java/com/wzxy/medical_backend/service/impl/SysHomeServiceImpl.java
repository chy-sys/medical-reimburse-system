package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.mapper.ChronicApplyMapper;
import com.wzxy.medical_backend.mapper.FamilyArchiveMapper;
import com.wzxy.medical_backend.service.ISysHomeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class SysHomeServiceImpl implements ISysHomeService {

    @Resource
    private ChronicApplyMapper applyMapper;
    @Resource
    private FamilyArchiveMapper familyMapper;

    @Override
    public Result<Map<String, Object>> getHomeStats() {
        Map<String, Object> stats = new HashMap<>();

        // 今日申请数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long todayApplyCount = applyMapper.selectCount(
                // ✅ 修复：显式指定泛型 ChronicApply
                new LambdaQueryWrapper<ChronicApply>()
                        .ge(ChronicApply::getApplyTime, todayStart)
        );

        // 待审核申请数
        long pendingAuditCount = applyMapper.selectCount(
                // ✅ 修复：显式指定泛型 ChronicApply
                new LambdaQueryWrapper<ChronicApply>()
                        .eq(ChronicApply::getAuditStatus, 0)
        );

        // 本月报销金额（已通过的）
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        BigDecimal monthReimburseAmount = applyMapper.selectList(
                        // ✅ 修复：显式指定泛型 ChronicApply
                        new LambdaQueryWrapper<ChronicApply>()
                                .eq(ChronicApply::getAuditStatus, 1)
                                .ge(ChronicApply::getApplyTime, monthStart)
                ).stream()
                .map(ChronicApply::getReimburseAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 参合家庭数
        long familyCount = familyMapper.selectCount(null);

        stats.put("todayApplyCount", todayApplyCount);
        stats.put("pendingAuditCount", pendingAuditCount);
        stats.put("monthReimburseAmount", monthReimburseAmount);
        stats.put("familyCount", familyCount);

        return Result.success(stats);
    }
}