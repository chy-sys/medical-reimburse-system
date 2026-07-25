package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ChronicCertificate;
import com.wzxy.medical_backend.vo.ChronicCertificateVO;

import java.util.List;
import java.util.Map;

public interface IChronicCertificateService extends IService<ChronicCertificate> {

    // 分页查询
    Result<Page<ChronicCertificateVO>> getCertPage(Integer pageNum, Integer pageSize,
                                                    String medicalCardNo, String name,
                                                    Integer diseaseId, Integer status,
                                                    String areaCode, String startDate, String endDate);

    // 新增慢病证（含完整校验）
    Result<?> addCert(ChronicCertificate certificate);

    // 修改慢病证
    Result<?> updateCert(ChronicCertificate certificate);

    // 删除/注销慢病证
    Result<?> deleteCert(Integer certificateId);
    Result<?> cancelCert(Integer certificateId);  // 注销（软删除）

    // 导出全量数据
    List<ChronicCertificateVO> getExportData(String medicalCardNo, Integer diseaseId,
                                              Integer status, String areaCode);

    // 统计查询
    List<Map<String, Object>> statByDisease(String areaCode);
    Map<String, Object> statStatus(String areaCode);

    // 🔴 报销联动：根据农合证号查询有效慢病证
    List<ChronicCertificateVO> selectValidCertsByMedicalCardNo(String medicalCardNo);

    // 🔴 报销联动：校验慢病证有效性（返回null=通过，返回字符串=错误信息）
    String validateCertForReimburse(Integer certificateId, String medicalCardNo, Integer diseaseId);
}