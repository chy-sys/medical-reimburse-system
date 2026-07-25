// com.wzxy.medical_backend.entity.PersonArchive
package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("person_archive")
public class PersonArchive {
    @TableId(type = IdType.AUTO)
    private Integer personId;
    private Integer familyId;
    private String medicalCardNo;
    private String name;
    private String idCard;
    private Integer gender;
    private Integer age;
    private String phone;
}