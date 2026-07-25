// com.wzxy.medical_backend.mapper.SysDepartmentMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.SysDepartment;
import com.wzxy.medical_backend.vo.SysDepartmentVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface SysDepartmentMapper extends BaseMapper<SysDepartment> {
    // 修改分页查询SQL，添加状态过滤
    @Select("SELECT " +
            "d.dept_id AS deptId, " +
            "d.dept_code AS deptCode, " +
            "d.dept_name AS deptName, " +
            "d.org_id AS orgId, " +
            "d.sort AS sort, " +
            "d.status AS status, " +
            "o.org_name AS orgName " +
            "FROM sys_department d " +
            "LEFT JOIN sys_medical_org o ON d.org_id = o.org_id " +
            "WHERE d.dept_name LIKE CONCAT('%', #{deptName}, '%') " +
            "AND (#{orgId} IS NULL OR d.org_id = #{orgId}) " +
            "AND d.status = 1 " +
            "ORDER BY d.org_id, d.sort " +
            "LIMIT #{offset}, #{pageSize}")
    List<SysDepartmentVO> selectDepartmentPage(@Param("deptName") String deptName,
                                               @Param("orgId") Integer orgId,
                                               @Param("offset") Integer offset,
                                               @Param("pageSize") Integer pageSize);

    // 同步修改统计SQL
    @Select("SELECT COUNT(*) FROM sys_department d " +
            "LEFT JOIN sys_medical_org o ON d.org_id = o.org_id " +
            "WHERE d.dept_name LIKE CONCAT('%', #{deptName}, '%') " +
            "AND (#{orgId} IS NULL OR d.org_id = #{orgId}) " +
            "AND d.status = 1 ")
    Long selectDepartmentCount(@Param("deptName") String deptName, @Param("orgId") Integer orgId);
    
    @Select("SELECT * FROM sys_department WHERE org_id = #{orgId} AND status = 1 ORDER BY sort")
    List<SysDepartment> selectByOrgId(Integer orgId);


}