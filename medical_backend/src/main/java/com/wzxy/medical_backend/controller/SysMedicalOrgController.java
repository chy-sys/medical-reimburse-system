package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysMedicalOrg;
import com.wzxy.medical_backend.service.ISysMedicalOrgService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/medicalOrg")
public class SysMedicalOrgController {
    @Resource
    private ISysMedicalOrgService orgService;

    @GetMapping("/page")
    @RequiresPermissions("sys:org:list")
    public Result<Page<SysMedicalOrg>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orgName,
            @RequestParam(required = false) String areaCode
    ) {
        return orgService.getOrgPage(pageNum, pageSize, orgName, areaCode);
    }

    @GetMapping("/list/{areaCode}")
    public Result<List<SysMedicalOrg>> getByArea(@PathVariable String areaCode) {
        return orgService.getByAreaCode(areaCode);
    }

    @PostMapping
    @RequiresPermissions("sys:org:add")
    public Result<?> add(@RequestBody SysMedicalOrg org) {
        return orgService.addOrg(org);
    }

    @PutMapping
    @RequiresPermissions("sys:org:edit")
    public Result<?> edit(@RequestBody SysMedicalOrg org) {
        return orgService.updateOrg(org);
    }

    @DeleteMapping("/{orgId}")
    @RequiresPermissions("sys:org:delete")
    public Result<?> del(@PathVariable Integer orgId) {
        return orgService.deleteOrg(orgId);
    }
}