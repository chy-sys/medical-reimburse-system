package com.wzxy.medical_backend.service;

import com.wzxy.medical_backend.common.Result;

import java.util.Map;

public interface ISysHomeService {
    Result<Map<String, Object>> getHomeStats();
}