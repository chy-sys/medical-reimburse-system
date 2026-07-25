package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysChronicDisease;
import java.util.List;

public interface ISysChronicDiseaseService extends IService<SysChronicDisease> {
    Result<Page<SysChronicDisease>> getDiseasePage(Integer pageNum, Integer pageSize, String diseaseName);
    Result<List<SysChronicDisease>> getAllDiseases();
    Result<?> addDisease(SysChronicDisease disease);
    Result<?> updateDisease(SysChronicDisease disease);
    Result<?> deleteDisease(Integer diseaseId);
}