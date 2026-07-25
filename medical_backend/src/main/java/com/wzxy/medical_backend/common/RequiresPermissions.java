package com.wzxy.medical_backend.common;

import java.lang.annotation.*;

/**
 * 权限注解：标记接口需要的权限标识
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermissions {
    String value(); // 权限标识（如sys:user:list）
}