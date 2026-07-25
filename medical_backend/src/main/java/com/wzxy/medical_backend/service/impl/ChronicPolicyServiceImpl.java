package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.entity.ChronicPolicy;
import com.wzxy.medical_backend.mapper.ChronicApplyMapper;
import com.wzxy.medical_backend.mapper.ChronicPolicyMapper;
import com.wzxy.medical_backend.service.IChronicPolicyService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ChronicPolicyServiceImpl extends ServiceImpl<ChronicPolicyMapper, ChronicPolicy>
        implements IChronicPolicyService {
    @Resource
    private ChronicPolicyMapper policyMapper;

    // 注入报销申请Mapper，用于校验引用关系
    @Resource
    private ChronicApplyMapper applyMapper;

    @Override
    public Result<Page<ChronicPolicy>> getPolicyPage(Integer pageNum, Integer pageSize, String policyYear) {
        Page<ChronicPolicy> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ChronicPolicy> wrapper = new LambdaQueryWrapper<>();
        // 年度非空时精确匹配，避免模糊匹配出无关数据
        wrapper.eq(policyYear != null && !policyYear.trim().isEmpty(), ChronicPolicy::getPolicyYear, policyYear)
                .orderByDesc(ChronicPolicy::getPolicyYear);
        Page<ChronicPolicy> policyPage = this.page(page, wrapper);
        return Result.success(policyPage);
    }

    @Override
    public Result<List<ChronicPolicy>> getAllPolicy() {
        List<ChronicPolicy> list = policyMapper.selectAllPolicy();
        return Result.success(list);
    }

    @Override
    public Result<?> addPolicy(ChronicPolicy policy) {
        // 1. 基础参数校验
        Result<?> validateResult = validatePolicyParam(policy);
        if (validateResult != null) {
            return validateResult;
        }

        // 2. 年度唯一性校验
        LambdaQueryWrapper<ChronicPolicy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChronicPolicy::getPolicyYear, policy.getPolicyYear());
        if (this.count(wrapper) > 0) {
            return Result.fail("该年度政策已存在");
        }

        boolean save = this.save(policy);
        return save ? Result.success(null) : Result.fail("新增政策失败");
    }

    @Override
    public Result<?> updatePolicy(ChronicPolicy policy) {
        // 1. 基础参数校验
        Result<?> validateResult = validatePolicyParam(policy);
        if (validateResult != null) {
            return validateResult;
        }

        // 2. 年度唯一性校验（排除自身）
        LambdaQueryWrapper<ChronicPolicy> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChronicPolicy::getPolicyYear, policy.getPolicyYear())
                .ne(ChronicPolicy::getPolicyId, policy.getPolicyId());
        if (this.count(wrapper) > 0) {
            return Result.fail("该年度政策已存在");
        }

        boolean update = this.updateById(policy);
        return update ? Result.success(null) : Result.fail("修改政策失败");
    }

    @Override
    public Result<?> deletePolicy(Integer policyId) {
        // 1. 校验政策是否存在
        ChronicPolicy policy = this.getById(policyId);
        if (policy == null) {
            return Result.fail("政策记录不存在");
        }

        // 2. 校验是否被报销申请引用
        LambdaQueryWrapper<ChronicApply> applyWrapper = new LambdaQueryWrapper<>();
        applyWrapper.eq(ChronicApply::getPolicyId, policyId);
        Long applyCount = applyMapper.selectCount(applyWrapper);
        if (applyCount > 0) {
            return Result.fail("该政策已被" + applyCount + "条报销申请引用，无法删除");
        }

        boolean del = this.removeById(policyId);
        return del ? Result.success(null) : Result.fail("删除政策失败");
    }

    /**
     * 政策参数统一校验方法
     */
    private Result<?> validatePolicyParam(ChronicPolicy policy) {
        // 校验年度格式：必须是4位数字
        if (policy.getPolicyYear() == null || !policy.getPolicyYear().matches("^\\d{4}$")) {
            return Result.fail("政策年度格式错误，请输入4位数字年份");
        }
        // 校验封顶线：必须大于0
        if (policy.getCapLine() == null || policy.getCapLine().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.fail("报销封顶线必须大于0");
        }
        // 校验报销比例：必须在0~1之间
        if (policy.getReimburseRatio() == null
                || policy.getReimburseRatio().compareTo(BigDecimal.ZERO) <= 0
                || policy.getReimburseRatio().compareTo(BigDecimal.ONE) > 0) {
            return Result.fail("报销比例必须在0~1之间");
        }
        return null;
    }
}