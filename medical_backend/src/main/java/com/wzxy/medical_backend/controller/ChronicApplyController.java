// com.wzxy.medical_backend.controller.ChronicApplyController
package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.service.IChronicApplyService;
import com.wzxy.medical_backend.service.IChronicCertificateService;
import com.wzxy.medical_backend.vo.ChronicApplyVO;
import com.wzxy.medical_backend.vo.ChronicCertificateVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/apply")
public class ChronicApplyController {
    @Resource
    private IChronicApplyService applyService;

    @Resource
    private IChronicCertificateService certificateService;

    // 分页查询报销申请列表
    @GetMapping("/page")
    @RequiresPermissions("biz:apply:list")
    public Result<Page<ChronicApplyVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String medicalCardNo,
            @RequestParam(required = false) Integer auditStatus
    ) {
        return applyService.getApplyPage(pageNum, pageSize, medicalCardNo, auditStatus);
    }

    // 查询申请详情
    @GetMapping("/{applyId}")
    @RequiresPermissions("biz:apply:query")
    public Result<ChronicApplyVO> getDetailById(@PathVariable Integer applyId) {
        return applyService.getApplyDetailById(applyId);
    }

    // 新增报销申请
    @PostMapping
    @RequiresPermissions("biz:apply:add")
    public Result<?> add(@RequestBody ChronicApply apply) {
        return applyService.addApply(apply);
    }

    // 修改报销申请
    @PutMapping
    @RequiresPermissions("biz:apply:edit")
    public Result<?> update(@RequestBody ChronicApply apply) {
        return applyService.updateApply(apply);
    }

    // 删除报销申请
    @DeleteMapping("/{applyId}")
    @RequiresPermissions("biz:apply:delete")
    public Result<?> delete(@PathVariable Integer applyId) {
        return applyService.deleteApply(applyId);
    }

    // 计算报销金额（前端实时计算用）
    @GetMapping("/calculate")
    @RequiresPermissions("biz:apply:add")
    public Result<?> calculateReimburse(
            @RequestParam BigDecimal totalCost,
            @RequestParam Integer policyId
    ) {
        return applyService.calculateReimburseAmount(totalCost, policyId);
    }

    // 🔴 报销发起前预校验慢病证（无有效慢病证→禁止报销）
    @GetMapping("/check-cert")
    @RequiresPermissions("biz:apply:add")
    public Result<?> checkCertificate(
            @RequestParam String medicalCardNo,
            @RequestParam(required = false) Integer diseaseId) {
        List<ChronicCertificateVO> validCerts = certificateService.selectValidCertsByMedicalCardNo(medicalCardNo);
        if (validCerts == null || validCerts.isEmpty()) {
            return Result.fail("未查到有效慢病证，无法发起报销");
        }
        if (diseaseId != null) {
            boolean match = validCerts.stream().anyMatch(c -> c.getDiseaseId().equals(diseaseId));
            if (!match) {
                return Result.fail("报销病种与证件登记病种不一致");
            }
        }
        return Result.success(validCerts);
    }

    // 🔴 全流程证件校验（包含过期、注销、病种匹配）
    @GetMapping("/validate-cert")
    @RequiresPermissions("biz:apply:add")
    public Result<?> validateCertificate(
            @RequestParam Integer certificateId,
            @RequestParam String medicalCardNo,
            @RequestParam(required = false) Integer diseaseId) {
        String error = certificateService.validateCertForReimburse(certificateId, medicalCardNo, diseaseId);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }
}
