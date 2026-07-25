package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysArea;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysAreaMapper extends BaseMapper<SysArea> {
    // 根据父级编码查询子区域
    @Select("SELECT * FROM sys_area WHERE parent_code = #{parentCode} ORDER BY area_code")
    List<SysArea> selectByParentCode(String parentCode);
}