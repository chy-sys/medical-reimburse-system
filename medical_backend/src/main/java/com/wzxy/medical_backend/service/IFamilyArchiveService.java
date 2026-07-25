package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.FamilyArchive;
import com.wzxy.medical_backend.vo.FamilyArchiveVO;

public interface IFamilyArchiveService extends IService<FamilyArchive> {
    Result<Page<FamilyArchiveVO>> getFamilyPage(Integer pageNum, Integer pageSize, String householderName);
    Result<?> addFamily(FamilyArchive family);
    Result<?> updateFamily(FamilyArchive family);
    Result<?> deleteFamily(Integer familyId);
}