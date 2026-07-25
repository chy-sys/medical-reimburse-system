// com.wzxy.medical_backend.service.impl.PersonArchiveServiceImpl
package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.PersonArchive;
import com.wzxy.medical_backend.mapper.PersonArchiveMapper;
import com.wzxy.medical_backend.service.IPersonArchiveService;
import com.wzxy.medical_backend.vo.PersonArchiveVO;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class PersonArchiveServiceImpl extends ServiceImpl<PersonArchiveMapper, PersonArchive> implements IPersonArchiveService {
    @Resource
    private PersonArchiveMapper personArchiveMapper;

    @Override
    public Result<Page<PersonArchiveVO>> getPersonPage(Integer pageNum, Integer pageSize, String name, String idCard, String medicalCardNo) {
        Page<PersonArchiveVO> page = new Page<>(pageNum, pageSize);
        Integer offset = (pageNum - 1) * pageSize;
        List<PersonArchiveVO> list = personArchiveMapper.selectPersonPage(name, idCard, medicalCardNo, offset, pageSize);
        Long total = personArchiveMapper.selectPersonCount(name, idCard, medicalCardNo);
        
        page.setRecords(list);
        page.setTotal(total);
        return Result.success(page);
    }

    @Override
    public Result<List<PersonArchive>> getPersonsByFamilyId(Integer familyId) {
        List<PersonArchive> list = personArchiveMapper.selectByFamilyId(familyId);
        return Result.success(list);
    }

    @Override
    public Result<PersonArchive> getPersonByMedicalCardNo(String medicalCardNo) {
        PersonArchive person = personArchiveMapper.selectByMedicalCardNo(medicalCardNo);
        return Result.success(person);
    }

    @Override
    public Result<?> addPerson(PersonArchive person) {
        // 校验农合证号唯一
        LambdaQueryWrapper<PersonArchive> cardWrapper = new LambdaQueryWrapper<>();
        cardWrapper.eq(PersonArchive::getMedicalCardNo, person.getMedicalCardNo());
        if (this.count(cardWrapper) > 0) {
            return Result.fail("农合证号已存在");
        }
        
        // 校验身份证号唯一
        LambdaQueryWrapper<PersonArchive> idWrapper = new LambdaQueryWrapper<>();
        idWrapper.eq(PersonArchive::getIdCard, person.getIdCard());
        if (this.count(idWrapper) > 0) {
            return Result.fail("身份证号已存在");
        }
        
        boolean success = this.save(person);
        return success ? Result.success(null) : Result.fail("新增参合人员失败");
    }

    @Override
    public Result<?> updatePerson(PersonArchive person) {
        // 校验农合证号唯一（排除自身）
        LambdaQueryWrapper<PersonArchive> cardWrapper = new LambdaQueryWrapper<>();
        cardWrapper.eq(PersonArchive::getMedicalCardNo, person.getMedicalCardNo())
                .ne(PersonArchive::getPersonId, person.getPersonId());
        if (this.count(cardWrapper) > 0) {
            return Result.fail("农合证号已存在");
        }
        
        // 校验身份证号唯一（排除自身）
        LambdaQueryWrapper<PersonArchive> idWrapper = new LambdaQueryWrapper<>();
        idWrapper.eq(PersonArchive::getIdCard, person.getIdCard())
                .ne(PersonArchive::getPersonId, person.getPersonId());
        if (this.count(idWrapper) > 0) {
            return Result.fail("身份证号已存在");
        }
        
        boolean success = this.updateById(person);
        return success ? Result.success(null) : Result.fail("修改参合人员失败");
    }

    @Override
    public Result<?> deletePerson(Integer personId) {
        // 可扩展：校验是否有缴费记录、慢病证、报销记录
        boolean success = this.removeById(personId);
        return success ? Result.success(null) : Result.fail("删除参合人员失败");
    }
}