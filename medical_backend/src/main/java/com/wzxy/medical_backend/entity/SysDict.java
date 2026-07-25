// com.wzxy.medical_backend.entity.SysDict
package com.wzxy.medical_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_dict")
public class SysDict {
    @TableId(type = IdType.AUTO)
    private Integer dictId;
    private String dictCode;
    private String dictName;
    private Integer status;
    private LocalDateTime createTime;
}