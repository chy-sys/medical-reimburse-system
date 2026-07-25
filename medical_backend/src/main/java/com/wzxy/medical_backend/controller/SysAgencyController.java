package com.wzxy.medical_backend.controller;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysAgency;
import com.wzxy.medical_backend.service.ISysAgencyService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;
@RestController
@RequestMapping("/api/agency")
public class SysAgencyController {
    @Resource
    private ISysAgencyService agencyService;

    @GetMapping("/page")
    @RequiresPermissions("sys:agency:list")
    public Result<Page<SysAgency>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String agencyName,
            @RequestParam(required = false) String areaCode
    ){
        return agencyService.getAgencyPage(pageNum,pageSize,agencyName,areaCode);
    }

    @GetMapping("/list/{areaCode}")
    public Result<List<SysAgency>> getByArea(@PathVariable String areaCode){
        return agencyService.getByAreaCode(areaCode);
    }

    @PostMapping
    @RequiresPermissions("sys:agency:add")
    public Result<?> add(@RequestBody SysAgency agency){
        return agencyService.addAgency(agency);
    }

    @PutMapping
    @RequiresPermissions("sys:agency:edit")
    public Result<?> edit(@RequestBody SysAgency agency){
        return agencyService.updateAgency(agency);
    }

    @DeleteMapping("/{agencyId}")
    @RequiresPermissions("sys:agency:delete")
    public Result<?> del(@PathVariable Integer agencyId){
        return agencyService.deleteAgency(agencyId);
    }
}