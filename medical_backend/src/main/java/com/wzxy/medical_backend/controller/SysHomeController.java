package com.wzxy.medical_backend.controller;

import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.service.ISysHomeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class SysHomeController {

    @Resource
    private ISysHomeService homeService;

    /**
     * 首页统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getHomeStats() {
        return homeService.getHomeStats();
    }
}