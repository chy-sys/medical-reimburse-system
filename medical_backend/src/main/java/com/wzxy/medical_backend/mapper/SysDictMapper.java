// com.wzxy.medical_backend.mapper.SysDictMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysDict;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysDictMapper extends BaseMapper<SysDict> {
    @Select("SELECT * FROM sys_dict WHERE status = 1 ORDER BY dict_code")
    List<SysDict> selectAllEnabled();
}