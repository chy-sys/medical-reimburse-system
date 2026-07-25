package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicPolicy;
import com.wzxy.medical_backend.service.IChronicPolicyService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/policy")
public class ChronicPolicyController {

    @Resource
    private IChronicPolicyService policyService;

    @GetMapping("/page")
    @RequiresPermissions("biz:policy:list")
    public Result<Page<ChronicPolicy>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String policyYear) {
        return policyService.getPolicyPage(pageNum, pageSize, policyYear);
    }

    @GetMapping("/list")
    public Result<List<ChronicPolicy>> getAll() {
        return policyService.getAllPolicy();
    }

    @PostMapping
    @RequiresPermissions("biz:policy:add")
    public Result<?> add(@RequestBody ChronicPolicy policy) {
        return policyService.addPolicy(policy);
    }

    @PutMapping
    @RequiresPermissions("biz:policy:edit")
    public Result<?> edit(@RequestBody ChronicPolicy policy) {
        return policyService.updatePolicy(policy);
    }

    @DeleteMapping("/{policyId}")
    @RequiresPermissions("biz:policy:delete")
    public Result<?> del(@PathVariable Integer policyId) {
        return policyService.deletePolicy(policyId);
    }
}