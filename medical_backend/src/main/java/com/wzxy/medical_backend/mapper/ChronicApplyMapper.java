// com.wzxy.medical_backend.mapper.ChronicApplyMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.ChronicApply;
import com.wzxy.medical_backend.vo.ChronicApplyVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ChronicApplyMapper extends BaseMapper<ChronicApply> {
    @Select("SELECT a.*, p.name, c.certificate_no, d.disease_name, " +
            "pol.policy_year, pol.cap_line, pol.reimburse_ratio, " +
            "CASE a.audit_status WHEN 0 THEN '待审核' WHEN 1 THEN '已通过' WHEN 2 THEN '已驳回' END AS audit_status_name " +
            "FROM chronic_apply a " +
            "LEFT JOIN person_archive p ON a.medical_card_no = p.medical_card_no " +
            "LEFT JOIN chronic_certificate c ON a.certificate_id = c.certificate_id " +
            "LEFT JOIN sys_chronic_disease d ON c.disease_id = d.disease_id " +
            "LEFT JOIN chronic_policy pol ON a.policy_id = pol.policy_id " +
            "WHERE (#{medicalCardNo} IS NULL OR a.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%')) " +
            "AND (#{auditStatus} IS NULL OR a.audit_status = #{auditStatus}) " +
            "ORDER BY a.apply_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<ChronicApplyVO> selectApplyPage(@Param("medicalCardNo") String medicalCardNo,
                                         @Param("auditStatus") Integer auditStatus,
                                         @Param("offset") Integer offset,
                                         @Param("pageSize") Integer pageSize);

    @Select("SELECT COUNT(*) FROM chronic_apply a " +
            "WHERE (#{medicalCardNo} IS NULL OR a.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%')) " +
            "AND (#{auditStatus} IS NULL OR a.audit_status = #{auditStatus})")
    Long selectApplyCount(@Param("medicalCardNo") String medicalCardNo,
                          @Param("auditStatus") Integer auditStatus);

    @Select("SELECT a.*, p.name, c.certificate_no, d.disease_name, " +
            "pol.policy_year, pol.cap_line, pol.reimburse_ratio, " +
            "CASE a.audit_status WHEN 0 THEN '待审核' WHEN 1 THEN '已通过' WHEN 2 THEN '已驳回' END AS audit_status_name " +
            "FROM chronic_apply a " +
            "LEFT JOIN person_archive p ON a.medical_card_no = p.medical_card_no " +
            "LEFT JOIN chronic_certificate c ON a.certificate_id = c.certificate_id " +
            "LEFT JOIN sys_chronic_disease d ON c.disease_id = d.disease_id " +
            "LEFT JOIN chronic_policy pol ON a.policy_id = pol.policy_id " +
            "WHERE a.apply_id = #{applyId}")
    ChronicApplyVO selectApplyDetailById(@Param("applyId") Integer applyId);
}