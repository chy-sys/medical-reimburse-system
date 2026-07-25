package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.ChronicCertificate;
import com.wzxy.medical_backend.vo.ChronicCertificateVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;
import java.util.Map;

public interface ChronicCertificateMapper extends BaseMapper<ChronicCertificate> {

    // 分页查询慢病证（含患者信息、疾病信息、区域、经办人）
    @Select("<script>" +
            "SELECT c.*, p.name, p.id_card, p.gender, " +
            "CASE p.gender WHEN 1 THEN '男' WHEN 2 THEN '女' ELSE '未知' END AS gender_name, " +
            "d.disease_name, d.disease_code, " +
            "f.family_code, f.householder_name, a.area_name, " +
            "u.real_name AS operator_name, " +
            "CASE c.status WHEN 1 THEN '有效' WHEN 2 THEN '过期' WHEN 3 THEN '注销' ELSE '未知' END AS status_name " +
            "FROM chronic_certificate c " +
            "LEFT JOIN person_archive p ON c.medical_card_no = p.medical_card_no " +
            "LEFT JOIN sys_chronic_disease d ON c.disease_id = d.disease_id " +
            "LEFT JOIN family_archive f ON p.family_id = f.family_id " +
            "LEFT JOIN sys_area a ON f.area_code = a.area_code " +
            "LEFT JOIN sys_user u ON c.operator_id = u.user_id " +
            "WHERE 1=1 " +
            "<if test='medicalCardNo != null and medicalCardNo != \"\"'>" +
            "AND c.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%') " +
            "</if>" +
            "<if test='name != null and name != \"\"'>" +
            "AND p.name LIKE CONCAT('%',#{name},'%') " +
            "</if>" +
            "<if test='diseaseId != null'>" +
            "AND c.disease_id = #{diseaseId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND c.status = #{status} " +
            "</if>" +
            "<if test='areaCode != null and areaCode != \"\"'>" +
            "AND f.area_code LIKE CONCAT(#{areaCode},'%') " +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND c.start_time >= #{startDate} " +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND c.start_time &lt;= #{endDate} " +
            "</if>" +
            "ORDER BY c.certificate_id DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<ChronicCertificateVO> selectCertPage(@Param("medicalCardNo") String medicalCardNo,
                                              @Param("name") String name,
                                              @Param("diseaseId") Integer diseaseId,
                                              @Param("status") Integer status,
                                              @Param("areaCode") String areaCode,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate,
                                              @Param("offset") Integer offset,
                                              @Param("pageSize") Integer pageSize);

    // 分页计数
    @Select("<script>" +
            "SELECT COUNT(*) FROM chronic_certificate c " +
            "LEFT JOIN person_archive p ON c.medical_card_no = p.medical_card_no " +
            "LEFT JOIN family_archive f ON p.family_id = f.family_id " +
            "WHERE 1=1 " +
            "<if test='medicalCardNo != null and medicalCardNo != \"\"'>" +
            "AND c.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%') " +
            "</if>" +
            "<if test='name != null and name != \"\"'>" +
            "AND p.name LIKE CONCAT('%',#{name},'%') " +
            "</if>" +
            "<if test='diseaseId != null'>" +
            "AND c.disease_id = #{diseaseId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND c.status = #{status} " +
            "</if>" +
            "<if test='areaCode != null and areaCode != \"\"'>" +
            "AND f.area_code LIKE CONCAT(#{areaCode},'%') " +
            "</if>" +
            "<if test='startDate != null and startDate != \"\"'>" +
            "AND c.start_time >= #{startDate} " +
            "</if>" +
            "<if test='endDate != null and endDate != \"\"'>" +
            "AND c.start_time &lt;= #{endDate} " +
            "</if>" +
            "</script>")
    Long selectCertCount(@Param("medicalCardNo") String medicalCardNo,
                         @Param("name") String name,
                         @Param("diseaseId") Integer diseaseId,
                         @Param("status") Integer status,
                         @Param("areaCode") String areaCode,
                         @Param("startDate") String startDate,
                         @Param("endDate") String endDate);

    // 导出全量数据（Excel）
    @Select("<script>" +
            "SELECT c.*, p.name, p.id_card, " +
            "CASE p.gender WHEN 1 THEN '男' WHEN 2 THEN '女' ELSE '未知' END AS gender_name, " +
            "d.disease_name, d.disease_code, " +
            "f.family_code, f.householder_name, a.area_name, " +
            "u.real_name AS operator_name, " +
            "CASE c.status WHEN 1 THEN '有效' WHEN 2 THEN '过期' WHEN 3 THEN '注销' ELSE '未知' END AS status_name " +
            "FROM chronic_certificate c " +
            "LEFT JOIN person_archive p ON c.medical_card_no = p.medical_card_no " +
            "LEFT JOIN sys_chronic_disease d ON c.disease_id = d.disease_id " +
            "LEFT JOIN family_archive f ON p.family_id = f.family_id " +
            "LEFT JOIN sys_area a ON f.area_code = a.area_code " +
            "LEFT JOIN sys_user u ON c.operator_id = u.user_id " +
            "WHERE 1=1 " +
            "<if test='medicalCardNo != null and medicalCardNo != \"\"'>" +
            "AND c.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%') " +
            "</if>" +
            "<if test='diseaseId != null'>" +
            "AND c.disease_id = #{diseaseId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND c.status = #{status} " +
            "</if>" +
            "<if test='areaCode != null and areaCode != \"\"'>" +
            "AND f.area_code LIKE CONCAT(#{areaCode},'%') " +
            "</if>" +
            "ORDER BY c.certificate_id DESC" +
            "</script>")
    List<ChronicCertificateVO> selectAllForExport(@Param("medicalCardNo") String medicalCardNo,
                                                  @Param("diseaseId") Integer diseaseId,
                                                  @Param("status") Integer status,
                                                  @Param("areaCode") String areaCode);

    // 统计：按病种统计本乡镇慢病证办理数量
    @Select("<script>" +
            "SELECT d.disease_name, d.disease_code, COUNT(c.certificate_id) AS cert_count " +
            "FROM chronic_certificate c " +
            "LEFT JOIN sys_chronic_disease d ON c.disease_id = d.disease_id " +
            "LEFT JOIN person_archive p ON c.medical_card_no = p.medical_card_no " +
            "LEFT JOIN family_archive f ON p.family_id = f.family_id " +
            "WHERE c.status != 3 " +
            "<if test='areaCode != null and areaCode != \"\"'>" +
            "AND f.area_code LIKE CONCAT(#{areaCode},'%') " +
            "</if>" +
            "GROUP BY d.disease_name, d.disease_code" +
            "</script>")
    List<Map<String, Object>> statByDisease(@Param("areaCode") String areaCode);

    // 统计：证件状态数量
    @Select("<script>" +
            "SELECT " +
            "SUM(CASE WHEN c.status = 1 THEN 1 ELSE 0 END) AS valid_count, " +
            "SUM(CASE WHEN c.status = 2 THEN 1 ELSE 0 END) AS expired_count, " +
            "SUM(CASE WHEN c.status = 3 THEN 1 ELSE 0 END) AS cancelled_count " +
            "FROM chronic_certificate c " +
            "LEFT JOIN person_archive p ON c.medical_card_no = p.medical_card_no " +
            "LEFT JOIN family_archive f ON p.family_id = f.family_id " +
            "WHERE 1=1 " +
            "<if test='areaCode != null and areaCode != \"\"'>" +
            "AND f.area_code LIKE CONCAT(#{areaCode},'%') " +
            "</if>" +
            "</script>")
    Map<String, Object> statStatus(@Param("areaCode") String areaCode);

    // 核心：报销时自动调取慢病证校验
    @Select("SELECT c.*, d.disease_name FROM chronic_certificate c " +
            "LEFT JOIN sys_chronic_disease d ON c.disease_id = d.disease_id " +
            "WHERE c.medical_card_no = #{medicalCardNo} AND c.status = 1 " +
            "AND c.start_time <= CURDATE() AND c.end_time >= CURDATE()")
    List<ChronicCertificateVO> selectValidCertsByMedicalCardNo(@Param("medicalCardNo") String medicalCardNo);
}