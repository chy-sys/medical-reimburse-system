package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysMedicalOrg;
import java.util.List;

public interface ISysMedicalOrgService extends IService<SysMedicalOrg> {
    Result<Page<SysMedicalOrg>> getOrgPage(Integer pageNum, Integer pageSize, String orgName, String areaCode);
    Result<List<SysMedicalOrg>> getByAreaCode(String areaCode);
    Result<?> addOrg(SysMedicalOrg org);
    Result<?> updateOrg(SysMedicalOrg org);
    Result<?> deleteOrg(Integer orgId);
}