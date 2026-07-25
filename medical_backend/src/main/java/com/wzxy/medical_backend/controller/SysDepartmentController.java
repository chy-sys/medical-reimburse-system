// com.wzxy.medical_backend.controller.SysDepartmentController
package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysDepartment;
import com.wzxy.medical_backend.service.ISysDepartmentService;
import com.wzxy.medical_backend.vo.SysDepartmentVO;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/department")
public class SysDepartmentController {
    @Resource
    private ISysDepartmentService departmentService;

    @GetMapping("/page")
    @RequiresPermissions("sys:dept:list")
    public Result<Page<SysDepartmentVO>> getDepartmentPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer orgId
    ) {
        return departmentService.getDepartmentPage(pageNum, pageSize, deptName, orgId);
    }

    @GetMapping("/list/{orgId}")
    public Result<List<SysDepartment>> getDepartmentsByOrgId(@PathVariable Integer orgId) {
        return departmentService.getDepartmentsByOrgId(orgId);
    }

    @PostMapping
    @RequiresPermissions("sys:dept:add")
    public Result<?> addDepartment(@RequestBody SysDepartment department) {
        return departmentService.addDepartment(department);
    }

    @PutMapping
    @RequiresPermissions("sys:dept:edit")
    public Result<?> updateDepartment(@RequestBody SysDepartment department) {
        return departmentService.updateDepartment(department);
    }

    @DeleteMapping("/{deptId}")
    @RequiresPermissions("sys:dept:delete")
    public Result<?> deleteDepartment(@PathVariable Integer deptId) {
        return departmentService.deleteDepartment(deptId);
    }
}