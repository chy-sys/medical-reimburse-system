// com.wzxy.medical_backend.service.IPersonArchiveService
package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.PersonArchive;
import com.wzxy.medical_backend.vo.PersonArchiveVO;
import java.util.List;

public interface IPersonArchiveService extends IService<PersonArchive> {
    Result<Page<PersonArchiveVO>> getPersonPage(Integer pageNum, Integer pageSize, String name, String idCard, String medicalCardNo);
    Result<List<PersonArchive>> getPersonsByFamilyId(Integer familyId);
    Result<PersonArchive> getPersonByMedicalCardNo(String medicalCardNo);
    Result<?> addPerson(PersonArchive person);
    Result<?> updatePerson(PersonArchive person);
    Result<?> deletePerson(Integer personId);
}