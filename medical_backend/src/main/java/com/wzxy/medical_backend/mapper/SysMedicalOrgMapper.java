package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysMedicalOrg;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysMedicalOrgMapper extends BaseMapper<SysMedicalOrg> {
    // 根据区域编码查询医疗机构（下拉框使用）
    @Select("SELECT * FROM sys_medical_org WHERE area_code = #{areaCode}")
    List<SysMedicalOrg> selectByAreaCode(String areaCode);
}