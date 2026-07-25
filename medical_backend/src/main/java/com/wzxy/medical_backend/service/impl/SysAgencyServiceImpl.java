package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysAgency;
import com.wzxy.medical_backend.entity.SysArea;
import com.wzxy.medical_backend.mapper.SysAgencyMapper;
import com.wzxy.medical_backend.mapper.SysAreaMapper;
import com.wzxy.medical_backend.service.ISysAgencyService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class SysAgencyServiceImpl extends ServiceImpl<SysAgencyMapper, SysAgency> implements ISysAgencyService {
    @Resource
    private SysAgencyMapper agencyMapper;

    // 注入区域表Mapper，用于校验区域编码
    @Resource
    private SysAreaMapper sysAreaMapper;

    @Override
    public Result<Page<SysAgency>> getAgencyPage(Integer pageNum, Integer pageSize, String agencyName, String areaCode) {
        Page<SysAgency> page = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<SysAgency> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(agencyName!=null && !agencyName.trim().isEmpty(), SysAgency::getAgencyName,agencyName)
                .eq(areaCode!=null && !areaCode.trim().isEmpty(), SysAgency::getAreaCode,areaCode)
                .orderByAsc(SysAgency::getAgencyCode);
        Page<SysAgency> pageData = this.page(page,wrapper);
        return Result.success(pageData);
    }

    @Override
    public Result<List<SysAgency>> getByAreaCode(String areaCode) {
        List<SysAgency> list = agencyMapper.selectByAreaCode(areaCode);
        return Result.success(list);
    }

    @Override
    public Result<?> addAgency(SysAgency agency) {
        LambdaQueryWrapper<SysAgency> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAgency::getAgencyCode,agency.getAgencyCode());
        if(this.count(wrapper)>0){
            return Result.fail("经办点编码已存在");
        }

        // ========== 新增：校验区域编码是否存在 ==========
        LambdaQueryWrapper<SysArea> areaWrapper = new LambdaQueryWrapper<>();
        areaWrapper.eq(SysArea::getAreaCode, agency.getAreaCode());
        Long areaCount = sysAreaMapper.selectCount(areaWrapper);
        if (areaCount == 0) {
            return Result.fail("所属区域编码不存在，请先在行政区域管理中添加");
        }
        // ==============================================

        boolean save = this.save(agency);
        return save?Result.success(null):Result.fail("新增失败");
    }

    @Override
    public Result<?> updateAgency(SysAgency agency) {
        LambdaQueryWrapper<SysAgency> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysAgency::getAgencyCode,agency.getAgencyCode())
                .ne(SysAgency::getAgencyId,agency.getAgencyId());
        if(this.count(wrapper)>0){
            return Result.fail("经办点编码已存在");
        }

        // ========== 新增：修改时同样校验区域编码 ==========
        LambdaQueryWrapper<SysArea> areaWrapper = new LambdaQueryWrapper<>();
        areaWrapper.eq(SysArea::getAreaCode, agency.getAreaCode());
        Long areaCount = sysAreaMapper.selectCount(areaWrapper);
        if (areaCount == 0) {
            return Result.fail("所属区域编码不存在，请先在行政区域管理中添加");
        }
        // ==============================================

        boolean update = this.updateById(agency);
        return update?Result.success(null):Result.fail("修改失败");
    }

    @Override
    public Result<?> deleteAgency(Integer agencyId) {
        boolean del = this.removeById(agencyId);
        return del?Result.success(null):Result.fail("删除失败");
    }
}