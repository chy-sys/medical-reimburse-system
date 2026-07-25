package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.FamilyArchive;
import com.wzxy.medical_backend.mapper.FamilyArchiveMapper;
import com.wzxy.medical_backend.service.IFamilyArchiveService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.FamilyArchiveVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class FamilyArchiveServiceImpl extends ServiceImpl<FamilyArchiveMapper, FamilyArchive> implements IFamilyArchiveService {

    @Resource
    private FamilyArchiveMapper familyArchiveMapper;

    @Override
    public Result<Page<FamilyArchiveVO>> getFamilyPage(Integer pageNum, Integer pageSize, String householderName) {
        Page<FamilyArchiveVO> page = new Page<>(pageNum, pageSize);
        // 计算偏移量
        Integer offset = (pageNum - 1) * pageSize;
        // 查询数据
        List<FamilyArchiveVO> list = familyArchiveMapper.selectFamilyPage(householderName, offset, pageSize);
        // 查询总记录数
        Long total = familyArchiveMapper.selectFamilyCount(householderName);

        page.setRecords(list);
        page.setTotal(total);
        return Result.success(page);
    }

    @Override
    public Result<?> addFamily(FamilyArchive family) {
        // 校验家庭编号唯一
        LambdaQueryWrapper<FamilyArchive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FamilyArchive::getFamilyCode, family.getFamilyCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("家庭编号已存在");
        }
        // 自动填充登记人ID
        family.setOperatorId(UserContextUtil.getUserId());
        boolean save = this.save(family);
        return save ? Result.success(null) : Result.fail("新增失败");
    }

    @Override
    public Result<?> updateFamily(FamilyArchive family) {
        // 校验家庭编号唯一（排除自身）
        LambdaQueryWrapper<FamilyArchive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FamilyArchive::getFamilyCode, family.getFamilyCode())
                .ne(FamilyArchive::getFamilyId, family.getFamilyId());
        if (this.count(wrapper) > 0) {
            return Result.fail("家庭编号已存在");
        }
        boolean update = this.updateById(family);
        return update ? Result.success(null) : Result.fail("修改失败");
    }

    @Override
    public Result<?> deleteFamily(Integer familyId) {
        // 可扩展：校验是否有参合人员关联
        boolean del = this.removeById(familyId);
        return del ? Result.success(null) : Result.fail("删除失败");
    }
}