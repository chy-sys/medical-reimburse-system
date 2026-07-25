package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysArea;
import java.util.List;

public interface ISysAreaService extends IService<SysArea> {
    Result<Page<SysArea>> getAreaPage(Integer pageNum, Integer pageSize, String areaName, String level);
    Result<List<SysArea>> getChildrenByParentCode(String parentCode);
    Result<?> addArea(SysArea area);
    Result<?> updateArea(SysArea area);
    Result<?> deleteArea(Integer areaId);
}