// com.wzxy.medical_backend.entity.SysDictItem
package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_dict_item")
public class SysDictItem {
    @TableId(type = IdType.AUTO)
    private Integer itemId;
    private Integer dictId;
    private String itemCode;
    private String itemName;
    private Integer sort;
    private Integer status;
}