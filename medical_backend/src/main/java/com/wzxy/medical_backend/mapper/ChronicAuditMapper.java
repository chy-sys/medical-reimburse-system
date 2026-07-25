// com.wzxy.medical_backend.mapper.ChronicAuditMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.ChronicAudit;
import com.wzxy.medical_backend.vo.ChronicAuditVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ChronicAuditMapper extends BaseMapper<ChronicAudit> {
    @Select("SELECT au.*, u.real_name AS auditor_name, a.apply_no, a.medical_card_no, p.name, " +
            "CASE au.audit_result WHEN 1 THEN '通过' WHEN 2 THEN '驳回' END AS audit_result_name " +
            "FROM chronic_audit au " +
            "LEFT JOIN sys_user u ON au.auditor_id = u.user_id " +
            "LEFT JOIN chronic_apply a ON au.apply_id = a.apply_id " +
            "LEFT JOIN person_archive p ON a.medical_card_no = p.medical_card_no " +
            "WHERE au.apply_id = #{applyId} " +
            "ORDER BY au.audit_time DESC")
    List<ChronicAuditVO> selectAuditHistoryByApplyId(@Param("applyId") Integer applyId);
}