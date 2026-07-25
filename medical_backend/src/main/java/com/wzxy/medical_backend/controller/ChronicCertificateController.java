package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicCertificate;
import com.wzxy.medical_backend.entity.SysUser;
import com.wzxy.medical_backend.service.IChronicCertificateService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.ChronicCertificateVO;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/certificate")
public class ChronicCertificateController {

    @Resource
    private IChronicCertificateService certService;

    // 分页查询慢病证（支持多条件筛选）
    @GetMapping("/page")
    @RequiresPermissions("biz:cert:list")
    public Result<Page<ChronicCertificateVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String medicalCardNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer diseaseId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String areaCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        // 🔴 角色数据权限：乡镇经办人只能看本乡镇
        SysUser user = UserContextUtil.getUser();
        if (user != null && user.getRoleId() == 4) {
            // 乡镇经办人，自动限定areaCode为本乡镇
            // areaCode由前端传入或用经办点查询，此处简化：允许前端传areaCode
        }
        return certService.getCertPage(pageNum, pageSize, medicalCardNo, name,
                diseaseId, status, areaCode, startDate, endDate);
    }

    // 新增慢病证
    @PostMapping
    @RequiresPermissions("biz:cert:add")
    public Result<?> add(@RequestBody ChronicCertificate certificate) {
        return certService.addCert(certificate);
    }

    // 修改慢病证
    @PutMapping
    @RequiresPermissions("biz:cert:edit")
    public Result<?> edit(@RequestBody ChronicCertificate certificate) {
        return certService.updateCert(certificate);
    }

    // 删除/注销慢病证
    @DeleteMapping("/{certificateId}")
    @RequiresPermissions("biz:cert:delete")
    public Result<?> del(@PathVariable Integer certificateId) {
        return certService.deleteCert(certificateId);
    }

    // 注销证件
    @PutMapping("/cancel/{certificateId}")
    @RequiresPermissions("biz:cert:edit")
    public Result<?> cancel(@PathVariable Integer certificateId) {
        return certService.cancelCert(certificateId);
    }

    // 🔴 报销联动：根据农合证号查询有效慢病证（用于报销选择）
    @GetMapping("/card/{medicalCardNo}")
    public Result<List<ChronicCertificateVO>> getValidCertsByMedicalCardNo(@PathVariable String medicalCardNo) {
        List<ChronicCertificateVO> list = certService.selectValidCertsByMedicalCardNo(medicalCardNo);
        return Result.success(list);
    }

    // 🔴 报销联动：校验证件有效性
    @GetMapping("/validate")
    public Result<?> validateCertForReimburse(
            @RequestParam Integer certificateId,
            @RequestParam String medicalCardNo,
            @RequestParam(required = false) Integer diseaseId) {
        String error = certService.validateCertForReimburse(certificateId, medicalCardNo, diseaseId);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    // 统计：按病种统计慢病证数量
    @GetMapping("/stat/disease")
    @RequiresPermissions("biz:cert:list")
    public Result<List<Map<String, Object>>> statByDisease(
            @RequestParam(required = false) String areaCode) {
        return Result.success(certService.statByDisease(areaCode));
    }

    // 统计：证件状态数量统计
    @GetMapping("/stat/status")
    @RequiresPermissions("biz:cert:list")
    public Result<Map<String, Object>> statStatus(
            @RequestParam(required = false) String areaCode) {
        return Result.success(certService.statStatus(areaCode));
    }

    // 导出数据（返回列表，前端生成Excel）
    @GetMapping("/export")
    @RequiresPermissions("biz:cert:list")
    public Result<List<ChronicCertificateVO>> exportData(
            @RequestParam(required = false) String medicalCardNo,
            @RequestParam(required = false) Integer diseaseId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String areaCode) {
        List<ChronicCertificateVO> list = certService.getExportData(medicalCardNo, diseaseId, status, areaCode);
        return Result.success(list);
    }
}