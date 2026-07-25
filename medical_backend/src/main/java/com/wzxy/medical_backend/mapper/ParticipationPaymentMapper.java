package com.wzxy.medical_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzxy.medical_backend.entity.ParticipationPayment;
import com.wzxy.medical_backend.vo.ParticipationPaymentVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface ParticipationPaymentMapper extends BaseMapper<ParticipationPayment> {

    @Select("SELECT p.*, pa.name, u.real_name AS realName " +
            "FROM participation_payment p " +
            "LEFT JOIN person_archive pa ON p.medical_card_no = pa.medical_card_no " +
            "LEFT JOIN sys_user u ON p.operator_id = u.user_id " +
            "WHERE (#{medicalCardNo} IS NULL OR p.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%')) " +
            "AND (#{payYear} IS NULL OR p.pay_year = #{payYear}) " +
            "ORDER BY p.pay_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<ParticipationPaymentVO> selectPaymentPage(@Param("medicalCardNo") String medicalCardNo,
                                                   @Param("payYear") String payYear,
                                                   @Param("offset") Integer offset,
                                                   @Param("pageSize") Integer pageSize);

    @Select("SELECT COUNT(*) FROM participation_payment p " +
            "WHERE (#{medicalCardNo} IS NULL OR p.medical_card_no LIKE CONCAT('%',#{medicalCardNo},'%')) " +
            "AND (#{payYear} IS NULL OR p.pay_year = #{payYear})")
    Long selectPaymentCount(@Param("medicalCardNo") String medicalCardNo, @Param("payYear") String payYear);
}