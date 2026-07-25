// com.wzxy.medical_backend.service.impl.ChronicApplyServiceImpl
package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.entity.ChronicCertificate;
import com.wzxy.medical_backend.entity.ChronicPolicy;
import com.wzxy.medical_backend.entity.PersonArchive;
import com.wzxy.medical_backend.mapper.ChronicApplyMapper;
import com.wzxy.medical_backend.mapper.ChronicCertificateMapper;
import com.wzxy.medical_backend.mapper.ChronicPolicyMapper;
import com.wzxy.medical_backend.mapper.PersonArchiveMapper;
import com.wzxy.medical_backend.service.IChronicApplyService;
import com.wzxy.medical_backend.vo.ChronicApplyVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChronicApplyServiceImpl extends ServiceImpl<ChronicApplyMapper, ChronicApply> implements IChronicApplyService {
    @Resource
    private ChronicApplyMapper applyMapper;
    @Resource
    private PersonArchiveMapper personMapper;
    @Resource
    private ChronicCertificateMapper certMapper;
    @Resource
    private ChronicPolicyMapper policyMapper;

    @Override
    public Result<Page<ChronicApplyVO>> getApplyPage(Integer pageNum, Integer pageSize, String medicalCardNo, Integer auditStatus) {
        Page<ChronicApplyVO> page = new Page<>(pageNum, pageSize);
        Integer offset = (pageNum - 1) * pageSize;
        List<ChronicApplyVO> list = applyMapper.selectApplyPage(medicalCardNo, auditStatus, offset, pageSize);
        Long total = applyMapper.selectApplyCount(medicalCardNo, auditStatus);
        
        page.setRecords(list);
        page.setTotal(total);
        return Result.success(page);
    }

    @Override
    public Result<ChronicApplyVO> getApplyDetailById(Integer applyId) {
        ChronicApplyVO detail = applyMapper.selectApplyDetailById(applyId);
        if (detail == null) {
            return Result.fail("申请记录不存在");
        }
        return Result.success(detail);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addApply(ChronicApply apply) {
        // 1. 校验农合证号是否存在
        PersonArchive person = personMapper.selectByMedicalCardNo(apply.getMedicalCardNo());
        if (person == null) {
            return Result.fail("农合证号不存在");
        }

        // 2. 校验慢病证是否存在且有效
        ChronicCertificate cert = certMapper.selectById(apply.getCertificateId());
        if (cert == null) {
            return Result.fail("慢病证不存在");
        }
        if (!cert.getMedicalCardNo().equals(apply.getMedicalCardNo())) {
            return Result.fail("慢病证与农合证号不匹配");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(cert.getStartTime().atStartOfDay()) || now.isAfter(cert.getEndTime().atStartOfDay())) {
            return Result.fail("慢病证已过期或未生效");
        }

        // 3. 校验报销政策是否存在
        ChronicPolicy policy = policyMapper.selectById(apply.getPolicyId());
        if (policy == null) {
            return Result.fail("报销政策不存在");
        }

        // 4. 校验申请单号唯一
        LambdaQueryWrapper<ChronicApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChronicApply::getApplyNo, apply.getApplyNo());
        if (this.count(wrapper) > 0) {
            return Result.fail("申请单号已存在");
        }

        // 5. 自动填充申请时间和审核状态
        apply.setApplyTime(now);
        apply.setAuditStatus(0); // 默认为待审核
        // 确保 reimburseAmount 不为 null（MySQL 字段无默认值，MyBatis-Plus NOT_NULL 策略会跳过 null）
        if (apply.getReimburseAmount() == null) {
            apply.setReimburseAmount(BigDecimal.ZERO);
        }

        boolean save = this.save(apply);
        return save ? Result.success(null) : Result.fail("提交报销申请失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateApply(ChronicApply apply) {
        // 只能修改待审核状态的申请
        ChronicApply oldApply = this.getById(apply.getApplyId());
        if (oldApply == null) {
            return Result.fail("申请记录不存在");
        }
        if (oldApply.getAuditStatus() != 0) {
            return Result.fail("只能修改待审核状态的申请");
        }

        // 校验申请单号唯一（排除自身）
        LambdaQueryWrapper<ChronicApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChronicApply::getApplyNo, apply.getApplyNo())
                .ne(ChronicApply::getApplyId, apply.getApplyId());
        if (this.count(wrapper) > 0) {
            return Result.fail("申请单号已存在");
        }

        boolean update = this.updateById(apply);
        return update ? Result.success(null) : Result.fail("修改申请失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteApply(Integer applyId) {
        // 只能删除待审核状态的申请
        ChronicApply apply = this.getById(applyId);
        if (apply == null) {
            return Result.fail("申请记录不存在");
        }
        if (apply.getAuditStatus() != 0) {
            return Result.fail("只能删除待审核状态的申请");
        }

        boolean del = this.removeById(applyId);
        return del ? Result.success(null) : Result.fail("删除申请失败");
    }

    @Override
    public Result<?> calculateReimburseAmount(BigDecimal totalCost, Integer policyId) {
        ChronicPolicy policy = policyMapper.selectById(policyId);
        if (policy == null) {
            return Result.fail("报销政策不存在");
        }

        // 计算报销金额：总费用 × 报销比例，不超过封顶线
        BigDecimal reimburseAmount = totalCost.multiply(policy.getReimburseRatio());
        if (reimburseAmount.compareTo(policy.getCapLine()) > 0) {
            reimburseAmount = policy.getCapLine();
        }

        return Result.success(reimburseAmount);
    }
}