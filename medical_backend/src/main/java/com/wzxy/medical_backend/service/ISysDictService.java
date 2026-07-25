// com.wzxy.medical_backend.service.ISysDictService
package com.wzxy.medical_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysDict;
import com.wzxy.medical_backend.entity.SysDictItem;
import java.util.List;

public interface ISysDictService extends IService<SysDict> {
    Result<Page<SysDict>> getDictPage(Integer pageNum, Integer pageSize, String dictName);
    Result<List<SysDictItem>> getDictItemsByDictId(Integer dictId);
    Result<List<SysDictItem>> getDictItemsByDictCode(String dictCode);
    Result<?> addDict(SysDict dict);
    Result<?> updateDict(SysDict dict);
    Result<?> deleteDict(Integer dictId);
    Result<?> addDictItem(SysDictItem item);
    Result<?> updateDictItem(SysDictItem item);
    Result<?> deleteDictItem(Integer itemId);
}