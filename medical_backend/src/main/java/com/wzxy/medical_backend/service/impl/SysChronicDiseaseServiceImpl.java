package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysChronicDisease;
import com.wzxy.medical_backend.mapper.SysChronicDiseaseMapper;
import com.wzxy.medical_backend.service.ISysChronicDiseaseService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysChronicDiseaseServiceImpl extends ServiceImpl<SysChronicDiseaseMapper, SysChronicDisease> implements ISysChronicDiseaseService {

    @Override
    public Result<Page<SysChronicDisease>> getDiseasePage(Integer pageNum, Integer pageSize, String diseaseName) {
        Page<SysChronicDisease> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysChronicDisease> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(diseaseName != null, SysChronicDisease::getDiseaseName, diseaseName)
                .orderByAsc(SysChronicDisease::getDiseaseCode);
        Page<SysChronicDisease> pageData = this.page(page, wrapper);
        return Result.success(pageData);
    }

    @Override
    public Result<List<SysChronicDisease>> getAllDiseases() {
        List<SysChronicDisease> list = this.baseMapper.selectAllEnabled();
        return Result.success(list);
    }

    @Override
    public Result<?> addDisease(SysChronicDisease disease) {
        // 校验编码唯一
        LambdaQueryWrapper<SysChronicDisease> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysChronicDisease::getDiseaseCode, disease.getDiseaseCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("慢病编码已存在");
        }
        boolean save = this.save(disease);
        return save ? Result.success(null) : Result.fail("新增失败");
    }

    @Override
    public Result<?> updateDisease(SysChronicDisease disease) {
        // 校验编码唯一（排除自身）
        LambdaQueryWrapper<SysChronicDisease> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysChronicDisease::getDiseaseCode, disease.getDiseaseCode())
                .ne(SysChronicDisease::getDiseaseId, disease.getDiseaseId());
        if (this.count(wrapper) > 0) {
            return Result.fail("慢病编码已存在");
        }
        boolean update = this.updateById(disease);
        return update ? Result.success(null) : Result.fail("修改失败");
    }

    @Override
    public Result<?> deleteDisease(Integer diseaseId) {
        // 可扩展：校验是否被慢病证引用
        boolean del = this.removeById(diseaseId);
        return del ? Result.success(null) : Result.fail("删除失败");
    }
}