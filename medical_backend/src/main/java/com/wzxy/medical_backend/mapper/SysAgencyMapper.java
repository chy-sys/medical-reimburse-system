package com.wzxy.medical_backend.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysAgency;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
public interface SysAgencyMapper extends BaseMapper<SysAgency> {
    //根据区域编码查询经办点（下拉框）
    @Select("select * from sys_agency where area_code = #{areaCode}")
    List<SysAgency> selectByAreaCode(@Param("areaCode") String areaCode);
}