// com.wzxy.medical_backend.controller.ChronicAuditController
package com.wzxy.medical_backend.controller;

import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicAudit;
import com.wzxy.medical_backend.service.IChronicAuditService;
import com.wzxy.medical_backend.vo.ChronicAuditVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class ChronicAuditController {
    @Resource
    private IChronicAuditService auditService;

    // 查询申请的审核历史
    @GetMapping("/history/{applyId}")
    @RequiresPermissions("biz:audit:query")
    public Result<List<ChronicAuditVO>> getHistoryByApplyId(@PathVariable Integer applyId) {
        return auditService.getAuditHistoryByApplyId(applyId);
    }

    // 审核报销申请
    @PostMapping
    @RequiresPermissions("biz:audit:operate")
    public Result<?> audit(@RequestBody ChronicAudit audit) {
        return auditService.auditApply(audit);
    }
}