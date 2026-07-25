package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.*;
import com.wzxy.medical_backend.mapper.*;
import com.wzxy.medical_backend.service.IChronicCertificateService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.ChronicCertificateVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ChronicCertificateServiceImpl extends ServiceImpl<ChronicCertificateMapper, ChronicCertificate>
        implements IChronicCertificateService {

    @Resource
    private ChronicCertificateMapper certMapper;
    @Resource
    private PersonArchiveMapper personMapper;
    @Resource
    private SysChronicDiseaseMapper diseaseMapper;
    @Resource
    private ParticipationPaymentMapper paymentMapper;

    @Override
    public Result<Page<ChronicCertificateVO>> getCertPage(Integer pageNum, Integer pageSize,
                                                           String medicalCardNo, String name,
                                                           Integer diseaseId, Integer status,
                                                           String areaCode, String startDate, String endDate) {
        Page<ChronicCertificateVO> page = new Page<>(pageNum, pageSize);
        Integer offset = (pageNum - 1) * pageSize;
        List<ChronicCertificateVO> list = certMapper.selectCertPage(medicalCardNo, name, diseaseId,
                status, areaCode, startDate, endDate, offset, pageSize);
        Long total = certMapper.selectCertCount(medicalCardNo, name, diseaseId, status,
                areaCode, startDate, endDate);
        page.setRecords(list);
        page.setTotal(total);
        return Result.success(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addCert(ChronicCertificate certificate) {
        // 1. 校验农合证号是否存在
        PersonArchive person = personMapper.selectByMedicalCardNo(certificate.getMedicalCardNo());
        if (person == null) {
            return Result.fail("农合证号不存在，请先登记参合人员信息");
        }

        // 2. 校验该人员是否已参合（缴费记录）
        LambdaQueryWrapper<ParticipationPayment> payWrapper = new LambdaQueryWrapper<>();
        payWrapper.eq(ParticipationPayment::getMedicalCardNo, certificate.getMedicalCardNo());
        if (paymentMapper.selectCount(payWrapper) == 0) {
            return Result.fail("该人员未参合缴费，禁止办理慢病证");
        }

        // 3. 校验慢病分类是否存在
        SysChronicDisease disease = diseaseMapper.selectById(certificate.getDiseaseId());
        if (disease == null) {
            return Result.fail("慢病分类不存在，请选择有效的慢病类型");
        }

        // 4. 一人一证校验：同一农合证号、同一慢病，只能有一个有效证
        LambdaQueryWrapper<ChronicCertificate> onePersonOneCert = new LambdaQueryWrapper<>();
        onePersonOneCert.eq(ChronicCertificate::getMedicalCardNo, certificate.getMedicalCardNo())
                .eq(ChronicCertificate::getDiseaseId, certificate.getDiseaseId())
                .eq(ChronicCertificate::getStatus, 1);
        if (this.count(onePersonOneCert) > 0) {
            return Result.fail("该人员已办理此慢病类型的有效证件，一人一证，不可重复办理");
        }

        // 5. 慢病证号唯一校验
        LambdaQueryWrapper<ChronicCertificate> noWrapper = new LambdaQueryWrapper<>();
        noWrapper.eq(ChronicCertificate::getCertificateNo, certificate.getCertificateNo());
        if (this.count(noWrapper) > 0) {
            return Result.fail("慢病证编号已存在，请使用唯一编号");
        }

        // 6. 自动填充数据
        SysUser currentUser = UserContextUtil.getUser();
        certificate.setOperatorId(currentUser != null ? currentUser.getUserId() : null);
        certificate.setCreateTime(LocalDateTime.now());
        certificate.setStatus(1); // 默认有效

        // 7. 自动更新状态（基于日期）
        updateStatusByDate(certificate);

        boolean save = this.save(certificate);
        return save ? Result.success(null) : Result.fail("新增慢病证失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateCert(ChronicCertificate certificate) {
        // 1. 证件号唯一校验（排除自身）
        LambdaQueryWrapper<ChronicCertificate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChronicCertificate::getCertificateNo, certificate.getCertificateNo())
                .ne(ChronicCertificate::getCertificateId, certificate.getCertificateId());
        if (this.count(wrapper) > 0) {
            return Result.fail("慢病证编号已存在");
        }

        // 2. 自动更新状态
        updateStatusByDate(certificate);

        boolean update = this.updateById(certificate);
        return update ? Result.success(null) : Result.fail("修改慢病证失败");
    }

    @Override
    public Result<?> deleteCert(Integer certificateId) {
        // 物理删除仅超级管理员可用，此处使用注销替代
        ChronicCertificate cert = this.getById(certificateId);
        if (cert == null) {
            return Result.fail("慢病证不存在");
        }
        cert.setStatus(3); // 注销
        boolean update = this.updateById(cert);
        return update ? Result.success(null) : Result.fail("删除失败");
    }

    @Override
    public Result<?> cancelCert(Integer certificateId) {
        ChronicCertificate cert = this.getById(certificateId);
        if (cert == null) {
            return Result.fail("慢病证不存在");
        }
        if (cert.getStatus() == 3) {
            return Result.fail("该证件已注销");
        }
        cert.setStatus(3);
        boolean update = this.updateById(cert);
        return update ? Result.success(null) : Result.fail("注销失败");
    }

    @Override
    public List<ChronicCertificateVO> getExportData(String medicalCardNo, Integer diseaseId,
                                                     Integer status, String areaCode) {
        return certMapper.selectAllForExport(medicalCardNo, diseaseId, status, areaCode);
    }

    @Override
    public List<Map<String, Object>> statByDisease(String areaCode) {
        return certMapper.statByDisease(areaCode);
    }

    @Override
    public Map<String, Object> statStatus(String areaCode) {
        return certMapper.statStatus(areaCode);
    }

    @Override
    public List<ChronicCertificateVO> selectValidCertsByMedicalCardNo(String medicalCardNo) {
        return certMapper.selectValidCertsByMedicalCardNo(medicalCardNo);
    }

    @Override
    public String validateCertForReimburse(Integer certificateId, String medicalCardNo, Integer diseaseId) {
        // 🔴 报销核心校验
        // 1. 查询慢病证是否存在
        ChronicCertificate cert = this.getById(certificateId);
        if (cert == null) {
            return "慢病证不存在";
        }

        // 2. 校验证件与农合证号是否匹配
        if (!cert.getMedicalCardNo().equals(medicalCardNo)) {
            return "慢病证与农合证号不匹配";
        }

        // 3. 校验证件状态
        if (cert.getStatus() == 3) {
            return "慢病证已注销，无法报销";
        }

        // 4. 校验证件是否过期
        LocalDate today = LocalDate.now();
        if (cert.getStartTime() != null && today.isBefore(cert.getStartTime())) {
            return "慢病证尚未生效，无法报销";
        }
        if (cert.getEndTime() != null && today.isAfter(cert.getEndTime())) {
            // 自动更新为过期状态
            cert.setStatus(2);
            this.updateById(cert);
            return "慢病证已过期，无法报销";
        }

        // 5. 校验病种是否匹配
        if (diseaseId != null && !cert.getDiseaseId().equals(diseaseId)) {
            return "报销病种与证件登记病种不一致，请核实";
        }

        return null; // 校验通过
    }

    // 自动根据日期更新证件状态
    private void updateStatusByDate(ChronicCertificate certificate) {
        if (certificate.getStatus() != null && certificate.getStatus() == 3) {
            return; // 已注销不更改
        }
        LocalDate today = LocalDate.now();
        if (certificate.getEndTime() != null && today.isAfter(certificate.getEndTime())) {
            certificate.setStatus(2); // 过期
        } else if (certificate.getStartTime() != null && today.isBefore(certificate.getStartTime())) {
            certificate.setStatus(1); // 尚未生效但仍为有效状态
        } else {
            certificate.setStatus(1); // 有效
        }
    }
}