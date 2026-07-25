package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ParticipationPayment;
import com.wzxy.medical_backend.service.IParticipationPaymentService;
import com.wzxy.medical_backend.vo.ParticipationPaymentVO;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/api/payment")
public class ParticipationPaymentController {

    @Resource
    private IParticipationPaymentService paymentService;

    @GetMapping("/page")
    @RequiresPermissions("biz:payment:list")
    public Result<Page<ParticipationPaymentVO>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String medicalCardNo,
            @RequestParam(required = false) String payYear) {
        return paymentService.getPaymentPage(pageNum, pageSize, medicalCardNo, payYear);
    }

    @PostMapping
    @RequiresPermissions("biz:payment:add")
    public Result<?> add(@RequestBody ParticipationPayment payment) {
        return paymentService.addPayment(payment);
    }

    @DeleteMapping("/{payId}")
    @RequiresPermissions("biz:payment:delete")
    public Result<?> del(@PathVariable Integer payId) {
        return paymentService.deletePayment(payId);
    }

    // 校验是否已参合（供慢病证办证时校验）
    @GetMapping("/check")
    public Result<Boolean> checkParticipated(@RequestParam String medicalCardNo) {
        return paymentService.checkParticipated(medicalCardNo);
    }
}
