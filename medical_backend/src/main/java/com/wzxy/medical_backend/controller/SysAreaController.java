package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysArea;
import com.wzxy.medical_backend.service.ISysAreaService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/area")
public class SysAreaController {
    @Resource
    private ISysAreaService sysAreaService;

    // 分页查询区域列表
    @GetMapping("/page")
    @RequiresPermissions("sys:area:list")
    public Result<Page<SysArea>> getAreaPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String areaName,
            @RequestParam(required = false) String level
    ) {
        return sysAreaService.getAreaPage(pageNum, pageSize, areaName, level);
    }

    // 根据父级编码查询子区域（下拉框使用）
    @GetMapping("/children/{parentCode}")
    public Result<List<SysArea>> getChildrenByParentCode(@PathVariable String parentCode) {
        return sysAreaService.getChildrenByParentCode(parentCode);
    }

    // 新增区域
    @PostMapping
    @RequiresPermissions("sys:area:add")
    public Result<?> addArea(@RequestBody SysArea area) {
        return sysAreaService.addArea(area);
    }

    // 修改区域
    @PutMapping
    @RequiresPermissions("sys:area:edit")
    public Result<?> updateArea(@RequestBody SysArea area) {
        return sysAreaService.updateArea(area);
    }

    // 删除区域
    @DeleteMapping("/{areaId}")
    @RequiresPermissions("sys:area:delete")
    public Result<?> deleteArea(@PathVariable Integer areaId) {
        return sysAreaService.deleteArea(areaId);
    }
}