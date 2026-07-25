// com.wzxy.medical_backend.vo.PersonArchiveVO
package com.wzxy.medical_backend.vo;

import com.wzxy.medical_backend.entity.PersonArchive;
import lombok.Data;

@Data
public class PersonArchiveVO extends PersonArchive {
    private String familyCode; // 家庭编号
    private String householderName; // 户主姓名
    private String areaName; // 所属区域名称
    private String genderName; // 性别名称
}