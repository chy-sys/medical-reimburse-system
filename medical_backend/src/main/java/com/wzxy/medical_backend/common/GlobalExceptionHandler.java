package com.wzxy.medical_backend.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 统一捕获所有Controller层的异常，返回标准Result格式
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 捕获所有运行时异常
     * @param e 异常对象
     * @return 统一错误结果
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        // 打印异常日志，方便排查问题
        log.error("系统运行异常：", e);
        return Result.fail("系统内部错误，请联系管理员");
    }

    /**
     * 捕获所有异常（兜底）
     * @param e 异常对象
     * @return 统一错误结果
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统未知异常：", e);
        return Result.fail("系统繁忙，请稍后再试");
    }
}