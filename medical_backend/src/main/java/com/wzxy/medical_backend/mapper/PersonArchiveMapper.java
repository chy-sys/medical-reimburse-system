// com.wzxy.medical_backend.mapper.PersonArchiveMapper
package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.PersonArchive;
import com.wzxy.medical_backend.vo.PersonArchiveVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface PersonArchiveMapper extends BaseMapper<PersonArchive> {
    @Select("SELECT p.*, f.family_code, f.householder_name, a.area_name, " +
            "CASE p.gender WHEN 1 THEN '男' WHEN 2 THEN '女' ELSE '未知' END AS gender_name " +
            "FROM person_archive p " +
            "LEFT JOIN family_archive f ON p.family_id = f.family_id " +
            "LEFT JOIN sys_area a ON f.area_code = a.area_code " +
            "WHERE p.name LIKE CONCAT('%', #{name}, '%') " +
            "AND (#{idCard} IS NULL OR p.id_card LIKE CONCAT('%', #{idCard}, '%')) " +
            "AND (#{medicalCardNo} IS NULL OR p.medical_card_no LIKE CONCAT('%', #{medicalCardNo}, '%')) " +
            "ORDER BY p.person_id DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<PersonArchiveVO> selectPersonPage(@Param("name") String name, 
                                           @Param("idCard") String idCard, 
                                           @Param("medicalCardNo") String medicalCardNo,
                                           @Param("offset") Integer offset, 
                                           @Param("pageSize") Integer pageSize);
    
    @Select("SELECT COUNT(*) FROM person_archive p " +
            "WHERE p.name LIKE CONCAT('%', #{name}, '%') " +
            "AND (#{idCard} IS NULL OR p.id_card LIKE CONCAT('%', #{idCard}, '%')) " +
            "AND (#{medicalCardNo} IS NULL OR p.medical_card_no LIKE CONCAT('%', #{medicalCardNo}, '%'))")
    Long selectPersonCount(@Param("name") String name, 
                           @Param("idCard") String idCard, 
                           @Param("medicalCardNo") String medicalCardNo);
    
    @Select("SELECT * FROM person_archive WHERE family_id = #{familyId} ORDER BY person_id")
    List<PersonArchive> selectByFamilyId(Integer familyId);
    
    @Select("SELECT * FROM person_archive WHERE medical_card_no = #{medicalCardNo}")
    PersonArchive selectByMedicalCardNo(String medicalCardNo);
}