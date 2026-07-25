package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysArea;
import com.wzxy.medical_backend.mapper.SysAreaMapper;
import com.wzxy.medical_backend.service.ISysAreaService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class SysAreaServiceImpl extends ServiceImpl<SysAreaMapper, SysArea> implements ISysAreaService {

    @Override
    public Result<Page<SysArea>> getAreaPage(Integer pageNum, Integer pageSize, String areaName, String level) {
        Page<SysArea> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysArea> wrapper = new LambdaQueryWrapper<>();
        // 修复：同时判断非null和非空字符串
        wrapper.like(areaName != null && !areaName.trim().isEmpty(), SysArea::getAreaName, areaName)
                .eq(level != null && !level.trim().isEmpty(), SysArea::getLevel, level)
                .orderByAsc(SysArea::getAreaCode);
        Page<SysArea> areaPage = this.page(page, wrapper);
        return Result.success(areaPage);
    }

    @Override
    public Result<List<SysArea>> getChildrenByParentCode(String parentCode) {
        List<SysArea> list = this.baseMapper.selectByParentCode(parentCode);
        return Result.success(list);
    }

    @Override
    public Result<?> addArea(SysArea area) {
        // 校验区域编码唯一
        LambdaQueryWrapper<SysArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysArea::getAreaCode, area.getAreaCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("区域编码已存在");
        }
        boolean success = this.save(area);
        return success ? Result.success(null) : Result.fail("新增区域失败");
    }

    @Override
    public Result<?> updateArea(SysArea area) {
        // 校验区域编码唯一（排除自身）
        LambdaQueryWrapper<SysArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysArea::getAreaCode, area.getAreaCode())
                .ne(SysArea::getAreaId, area.getAreaId());
        if (this.count(wrapper) > 0) {
            return Result.fail("区域编码已存在");
        }
        boolean success = this.updateById(area);
        return success ? Result.success(null) : Result.fail("修改区域失败");
    }

    @Override
    public Result<?> deleteArea(Integer areaId) {
        // 检查是否有子区域
        SysArea area = this.getById(areaId);
        if (area == null) {
            return Result.fail("区域不存在");
        }
        LambdaQueryWrapper<SysArea> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysArea::getParentCode, area.getAreaCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("该区域下有子区域，无法删除");
        }
        boolean success = this.removeById(areaId);
        return success ? Result.success(null) : Result.fail("删除区域失败");
    }
}