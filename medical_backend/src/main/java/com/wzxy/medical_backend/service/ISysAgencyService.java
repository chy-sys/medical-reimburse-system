package com.wzxy.medical_backend.service;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysAgency;
import java.util.List;
public interface ISysAgencyService extends IService<SysAgency> {
    Result<Page<SysAgency>> getAgencyPage(Integer pageNum,Integer pageSize,String agencyName,String areaCode);
    Result<List<SysAgency>> getByAreaCode(String areaCode);
    Result<?> addAgency(SysAgency agency);
    Result<?> updateAgency(SysAgency agency);
    Result<?> deleteAgency(Integer agencyId);
}