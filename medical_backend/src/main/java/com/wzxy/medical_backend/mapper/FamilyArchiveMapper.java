// 修改com.wzxy.medical_backend.mapper.FamilyArchiveMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.FamilyArchive;
import com.wzxy.medical_backend.vo.FamilyArchiveVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface FamilyArchiveMapper extends BaseMapper<FamilyArchive> {
    // 修复分页查询，添加LIMIT和OFFSET
    @Select("SELECT f.*, a.area_name, u.real_name AS operator_name " +
            "FROM family_archive f " +
            "LEFT JOIN sys_area a ON f.area_code = a.area_code " +
            "LEFT JOIN sys_user u ON f.operator_id = u.user_id " +
            "WHERE f.householder_name LIKE CONCAT('%', #{householderName}, '%') " +
            "ORDER BY f.family_id DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<FamilyArchiveVO> selectFamilyPage(@Param("householderName") String householderName, 
                                           @Param("offset") Integer offset, 
                                           @Param("pageSize") Integer pageSize);
    
    // 新增查询总记录数
    @Select("SELECT COUNT(*) FROM family_archive f " +
            "WHERE f.householder_name LIKE CONCAT('%', #{householderName}, '%')")
    Long selectFamilyCount(@Param("householderName") String householderName);
}