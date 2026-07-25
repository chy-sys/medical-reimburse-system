// com.wzxy.medical_backend.controller.PersonArchiveController
package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.PersonArchive;
import com.wzxy.medical_backend.service.IPersonArchiveService;
import com.wzxy.medical_backend.vo.PersonArchiveVO;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/person")
public class PersonArchiveController {
    @Resource
    private IPersonArchiveService personArchiveService;

    @GetMapping("/page")
    @RequiresPermissions("biz:person:list")
    public Result<Page<PersonArchiveVO>> getPersonPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String idCard,
            @RequestParam(required = false) String medicalCardNo
    ) {
        return personArchiveService.getPersonPage(pageNum, pageSize, name, idCard, medicalCardNo);
    }

    @GetMapping("/family/{familyId}")
    public Result<List<PersonArchive>> getPersonsByFamilyId(@PathVariable Integer familyId) {
        return personArchiveService.getPersonsByFamilyId(familyId);
    }

    @GetMapping("/card/{medicalCardNo}")
    public Result<PersonArchive> getPersonByMedicalCardNo(@PathVariable String medicalCardNo) {
        return personArchiveService.getPersonByMedicalCardNo(medicalCardNo);
    }

    @PostMapping
    @RequiresPermissions("biz:person:add")
    public Result<?> addPerson(@RequestBody PersonArchive person) {
        return personArchiveService.addPerson(person);
    }

    @PutMapping
    @RequiresPermissions("biz:person:edit")
    public Result<?> updatePerson(@RequestBody PersonArchive person) {
        return personArchiveService.updatePerson(person);
    }

    @DeleteMapping("/{personId}")
    @RequiresPermissions("biz:person:delete")
    public Result<?> deletePerson(@PathVariable Integer personId) {
        return personArchiveService.deletePerson(personId);
    }
}