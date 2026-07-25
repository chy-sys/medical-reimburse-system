package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysMedicalOrg;
import com.wzxy.medical_backend.mapper.SysMedicalOrgMapper;
import com.wzxy.medical_backend.service.ISysMedicalOrgService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class SysMedicalOrgServiceImpl extends ServiceImpl<SysMedicalOrgMapper, SysMedicalOrg> implements ISysMedicalOrgService {
    @Resource
    private SysMedicalOrgMapper orgMapper;

    // SysMedicalOrgServiceImpl.java
    @Override
    public Result<Page<SysMedicalOrg>> getOrgPage(Integer pageNum, Integer pageSize, String orgName, String areaCode) {
        Page<SysMedicalOrg> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysMedicalOrg> wrapper = new LambdaQueryWrapper<>();

        // 机构名称：非空才模糊查询
        if (orgName != null && !orgName.trim().isEmpty()) {
            wrapper.like(SysMedicalOrg::getOrgName, orgName);
        }
        // 区域编码：非空才精确查询
        if (areaCode != null && !areaCode.trim().isEmpty()) {
            wrapper.eq(SysMedicalOrg::getAreaCode, areaCode);
        }

        wrapper.orderByAsc(SysMedicalOrg::getOrgCode);
        Page<SysMedicalOrg> pageData = this.page(page, wrapper);
        return Result.success(pageData);
    }

    @Override
    public Result<List<SysMedicalOrg>> getByAreaCode(String areaCode) {
        List<SysMedicalOrg> list = orgMapper.selectByAreaCode(areaCode);
        return Result.success(list);
    }

    @Override
    public Result<?> addOrg(SysMedicalOrg org) {
        LambdaQueryWrapper<SysMedicalOrg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMedicalOrg::getOrgCode, org.getOrgCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("机构编码已存在");
        }
        boolean save = this.save(org);
        return save ? Result.success(null) : Result.fail("新增失败");
    }

    @Override
    public Result<?> updateOrg(SysMedicalOrg org) {
        LambdaQueryWrapper<SysMedicalOrg> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMedicalOrg::getOrgCode, org.getOrgCode())
                .ne(SysMedicalOrg::getOrgId, org.getOrgId());
        if (this.count(wrapper) > 0) {
            return Result.fail("机构编码已存在");
        }
        boolean update = this.updateById(org);
        return update ? Result.success(null) : Result.fail("修改失败");
    }

    @Override
    public Result<?> deleteOrg(Integer orgId) {
        // 可扩展：校验是否被引用，暂时直接删除
        boolean del = this.removeById(orgId);
        return del ? Result.success(null) : Result.fail("删除失败");
    }
}