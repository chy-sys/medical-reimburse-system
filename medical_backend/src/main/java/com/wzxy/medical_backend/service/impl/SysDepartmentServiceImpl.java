// com.wzxy.medical_backend.service.impl.SysDepartmentServiceImpl
package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysDepartment;
import com.wzxy.medical_backend.mapper.SysDepartmentMapper;
import com.wzxy.medical_backend.service.ISysDepartmentService;
import com.wzxy.medical_backend.vo.SysDepartmentVO;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class SysDepartmentServiceImpl extends ServiceImpl<SysDepartmentMapper, SysDepartment> implements ISysDepartmentService {
    @Resource
    private SysDepartmentMapper departmentMapper;

    @Override
    public Result<Page<SysDepartmentVO>> getDepartmentPage(Integer pageNum, Integer pageSize, String deptName, Integer orgId) {
        Page<SysDepartmentVO> page = new Page<>(pageNum, pageSize);
        // 计算偏移量
        Integer offset = (pageNum - 1) * pageSize;
        // 修改Mapper查询，添加LIMIT和OFFSET
        List<SysDepartmentVO> list = departmentMapper.selectDepartmentPage(deptName, orgId, offset, pageSize);
        // 查询总记录数
        Long total = departmentMapper.selectDepartmentCount(deptName, orgId);

        page.setRecords(list);
        page.setTotal(total);
        return Result.success(page);
    }

    @Override
    public Result<List<SysDepartment>> getDepartmentsByOrgId(Integer orgId) {
        List<SysDepartment> list = departmentMapper.selectByOrgId(orgId);
        return Result.success(list);
    }

    @Override
    public Result<?> addDepartment(SysDepartment department) {
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getDeptCode, department.getDeptCode())
                .eq(SysDepartment::getOrgId, department.getOrgId());
        if (this.count(wrapper) > 0) {
            return Result.fail("该医疗机构下科室编码已存在");
        }
        boolean success = this.save(department);
        return success ? Result.success(null) : Result.fail("新增科室失败");
    }

    @Override
    public Result<?> updateDepartment(SysDepartment department) {
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getDeptCode, department.getDeptCode())
                .eq(SysDepartment::getOrgId, department.getOrgId())
                .ne(SysDepartment::getDeptId, department.getDeptId());
        if (this.count(wrapper) > 0) {
            return Result.fail("该医疗机构下科室编码已存在");
        }
        boolean success = this.updateById(department);
        return success ? Result.success(null) : Result.fail("修改科室失败");
    }

    @Override
    public Result<?> deleteDepartment(Integer deptId) {
        boolean success = this.removeById(deptId);
        return success ? Result.success(null) : Result.fail("删除科室失败");
    }
}