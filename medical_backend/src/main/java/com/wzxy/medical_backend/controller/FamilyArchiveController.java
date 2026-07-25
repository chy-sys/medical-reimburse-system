package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.FamilyArchive;
import com.wzxy.medical_backend.service.IFamilyArchiveService;
import com.wzxy.medical_backend.vo.FamilyArchiveVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/family")
public class FamilyArchiveController {
    @Resource
    private IFamilyArchiveService familyService;

    // 分页查询家庭档案
    @GetMapping("/page")
    @RequiresPermissions("biz:family:list")
    public Result<Page<FamilyArchiveVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String householderName
    ) {
        return familyService.getFamilyPage(pageNum, pageSize, householderName);
    }

    // 新增家庭档案
    @PostMapping
    @RequiresPermissions("biz:family:add")
    public Result<?> add(@RequestBody FamilyArchive family) {
        return familyService.addFamily(family);
    }

    // 修改家庭档案
    @PutMapping
    @RequiresPermissions("biz:family:edit")
    public Result<?> edit(@RequestBody FamilyArchive family) {
        return familyService.updateFamily(family);
    }

    // 删除家庭档案
    @DeleteMapping("/{familyId}")
    @RequiresPermissions("biz:family:delete")
    public Result<?> del(@PathVariable Integer familyId) {
        return familyService.deleteFamily(familyId);
    }
}