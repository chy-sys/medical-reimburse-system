package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.ParticipationPayment;
import com.wzxy.medical_backend.entity.PersonArchive;
import com.wzxy.medical_backend.mapper.ParticipationPaymentMapper;
import com.wzxy.medical_backend.mapper.PersonArchiveMapper;
import com.wzxy.medical_backend.service.IParticipationPaymentService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import com.wzxy.medical_backend.vo.ParticipationPaymentVO;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class ParticipationPaymentServiceImpl extends ServiceImpl<ParticipationPaymentMapper, ParticipationPayment>
        implements IParticipationPaymentService {

    @Resource
    private ParticipationPaymentMapper paymentMapper;
    @Resource
    private PersonArchiveMapper personArchiveMapper;

    @Override
    public Result<Page<ParticipationPaymentVO>> getPaymentPage(Integer pageNum, Integer pageSize, String medicalCardNo, String payYear) {
        // 将空字符串转为null，避免MyBatis将''作为有效参数匹配所有记录
        if (medicalCardNo != null && medicalCardNo.trim().isEmpty()) medicalCardNo = null;
        if (payYear != null && payYear.trim().isEmpty()) payYear = null;
        Page<ParticipationPaymentVO> page = new Page<>(pageNum, pageSize);
        Integer offset = (pageNum - 1) * pageSize;
        List<ParticipationPaymentVO> list = paymentMapper.selectPaymentPage(medicalCardNo, payYear, offset, pageSize);
        Long total = paymentMapper.selectPaymentCount(medicalCardNo, payYear);
        page.setRecords(list);
        page.setTotal(total);
        return Result.success(page);
    }

    @Override
    public Result<?> addPayment(ParticipationPayment payment) {
        // 校验农合证号是否存在
        PersonArchive person = personArchiveMapper.selectByMedicalCardNo(payment.getMedicalCardNo());
        if (person == null) {
            return Result.fail("农合证号不存在");
        }
        // 自动填充操作员ID
        payment.setOperatorId(UserContextUtil.getUserId());
        boolean save = this.save(payment);
        return save ? Result.success(null) : Result.fail("缴费登记失败");
    }

    @Override
    public Result<?> deletePayment(Integer payId) {
        boolean del = this.removeById(payId);
        return del ? Result.success(null) : Result.fail("删除缴费记录失败");
    }

    @Override
    public Result<Boolean> checkParticipated(String medicalCardNo) {
        List<ParticipationPayment> list = this.lambdaQuery()
                .eq(ParticipationPayment::getMedicalCardNo, medicalCardNo).list();
        return Result.success(list != null && !list.isEmpty());
    }
}
