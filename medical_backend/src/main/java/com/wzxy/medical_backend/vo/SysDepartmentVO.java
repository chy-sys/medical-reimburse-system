// com.wzxy.medical_backend.vo.SysDepartmentVO
package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.SysDepartment;
import lombok.Data;

@Data
public class SysDepartmentVO extends SysDepartment {
    private String orgName; // 所属医疗机构名称
}