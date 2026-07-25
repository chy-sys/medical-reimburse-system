// com.wzxy.medical_backend.mapper.SysDictItemMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysDictItem;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysDictItemMapper extends BaseMapper<SysDictItem> {
    @Select("SELECT * FROM sys_dict_item WHERE dict_id = #{dictId} AND status = 1 ORDER BY sort")
    List<SysDictItem> selectByDictId(Integer dictId);
    
    @Select("SELECT di.* FROM sys_dict_item di " +
            "INNER JOIN sys_dict d ON di.dict_id = d.dict_id " +
            "WHERE d.dict_code = #{dictCode} AND di.status = 1 ORDER BY di.sort")
    List<SysDictItem> selectByDictCode(String dictCode);
}