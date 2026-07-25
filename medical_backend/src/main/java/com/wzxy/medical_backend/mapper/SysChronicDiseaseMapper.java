package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysChronicDisease;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysChronicDiseaseMapper extends BaseMapper<SysChronicDisease> {
    // 查询所有启用的慢病（下拉框使用）
    @Select("SELECT * FROM sys_chronic_disease ORDER BY disease_code")
    List<SysChronicDisease> selectAllEnabled();
}