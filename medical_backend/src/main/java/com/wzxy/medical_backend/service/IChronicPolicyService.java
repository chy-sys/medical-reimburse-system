package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicPolicy;
import java.util.List;

public interface IChronicPolicyService extends IService<ChronicPolicy> {
    Result<Page<ChronicPolicy>> getPolicyPage(Integer pageNum, Integer pageSize, String policyYear);
    Result<List<ChronicPolicy>> getAllPolicy();
    Result<?> addPolicy(ChronicPolicy policy);
    Result<?> updatePolicy(ChronicPolicy policy);
    Result<?> deletePolicy(Integer policyId);
}