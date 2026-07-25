package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.ChronicPolicy;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface ChronicPolicyMapper extends BaseMapper<ChronicPolicy> {
    @Select("SELECT * FROM chronic_policy ORDER BY policy_year DESC")
    List<ChronicPolicy> selectAllPolicy();
}