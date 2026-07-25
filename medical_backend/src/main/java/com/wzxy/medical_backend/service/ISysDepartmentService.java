// com.wzxy.medical_backend.service.ISysDepartmentService
package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysDepartment;
import com.wzxy.medical_backend.vo.SysDepartmentVO;
import java.util.List;

public interface ISysDepartmentService extends IService<SysDepartment> {
    Result<Page<SysDepartmentVO>> getDepartmentPage(Integer pageNum, Integer pageSize, String deptName, Integer orgId);
    Result<List<SysDepartment>> getDepartmentsByOrgId(Integer orgId);
    Result<?> addDepartment(SysDepartment department);
    Result<?> updateDepartment(SysDepartment department);
    Result<?> deleteDepartment(Integer deptId);
}