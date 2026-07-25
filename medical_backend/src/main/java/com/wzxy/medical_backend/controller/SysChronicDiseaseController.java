package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysChronicDisease;
import com.wzxy.medical_backend.service.ISysChronicDiseaseService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/chronic")
public class SysChronicDiseaseController {
    @Resource
    private ISysChronicDiseaseService diseaseService;

    // 分页查询慢病列表
    @GetMapping("/page")
    @RequiresPermissions("sys:chronic:list")
    public Result<Page<SysChronicDisease>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String diseaseName
    ) {
        return diseaseService.getDiseasePage(pageNum, pageSize, diseaseName);
    }

    // 查询所有慢病（下拉框）
    @GetMapping("/list")
    public Result<List<SysChronicDisease>> getAllDiseases() {
        return diseaseService.getAllDiseases();
    }

    // 新增慢病
    @PostMapping
    @RequiresPermissions("sys:chronic:add")
    public Result<?> add(@RequestBody SysChronicDisease disease) {
        return diseaseService.addDisease(disease);
    }

    // 修改慢病
    @PutMapping
    @RequiresPermissions("sys:chronic:edit")
    public Result<?> edit(@RequestBody SysChronicDisease disease) {
        return diseaseService.updateDisease(disease);
    }

    // 删除慢病
    @DeleteMapping("/{diseaseId}")
    @RequiresPermissions("sys:chronic:delete")
    public Result<?> del(@PathVariable Integer diseaseId) {
        return diseaseService.deleteDisease(diseaseId);
    }
}