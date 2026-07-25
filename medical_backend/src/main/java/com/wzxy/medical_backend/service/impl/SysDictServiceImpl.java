// com.wzxy.medical_backend.service.impl.SysDictServiceImpl
package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysDict;
import com.wzxy.medical_backend.entity.SysDictItem;
import com.wzxy.medical_backend.mapper.SysDictItemMapper;
import com.wzxy.medical_backend.mapper.SysDictMapper;
import com.wzxy.medical_backend.service.ISysDictService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.List;

@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements ISysDictService {
    @Resource
    private SysDictItemMapper dictItemMapper;

    @Override
    public Result<Page<SysDict>> getDictPage(Integer pageNum, Integer pageSize, String dictName) {
        Page<SysDict> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(dictName != null, SysDict::getDictName, dictName)
                .orderByAsc(SysDict::getDictCode);
        Page<SysDict> dictPage = this.page(page, wrapper);
        return Result.success(dictPage);
    }

    @Override
    public Result<List<SysDictItem>> getDictItemsByDictId(Integer dictId) {
        List<SysDictItem> items = dictItemMapper.selectByDictId(dictId);
        return Result.success(items);
    }

    @Override
    public Result<List<SysDictItem>> getDictItemsByDictCode(String dictCode) {
        List<SysDictItem> items = dictItemMapper.selectByDictCode(dictCode);
        return Result.success(items);
    }

    @Override
    public Result<?> addDict(SysDict dict) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictCode, dict.getDictCode());
        if (this.count(wrapper) > 0) {
            return Result.fail("字典编码已存在");
        }
        boolean success = this.save(dict);
        return success ? Result.success(null) : Result.fail("新增字典失败");
    }

    @Override
    public Result<?> updateDict(SysDict dict) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getDictCode, dict.getDictCode())
                .ne(SysDict::getDictId, dict.getDictId());
        if (this.count(wrapper) > 0) {
            return Result.fail("字典编码已存在");
        }
        boolean success = this.updateById(dict);
        return success ? Result.success(null) : Result.fail("修改字典失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteDict(Integer dictId) {
        // 删除字典项
        LambdaQueryWrapper<SysDictItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SysDictItem::getDictId, dictId);
        dictItemMapper.delete(itemWrapper);
        // 删除字典
        boolean success = this.removeById(dictId);
        return success ? Result.success(null) : Result.fail("删除字典失败");
    }

    @Override
    public Result<?> addDictItem(SysDictItem item) {
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictItem::getDictId, item.getDictId())
                .eq(SysDictItem::getItemCode, item.getItemCode());
        if (dictItemMapper.selectCount(wrapper) > 0) {
            return Result.fail("字典项编码已存在");
        }
        boolean success = dictItemMapper.insert(item) > 0;
        return success ? Result.success(null) : Result.fail("新增字典项失败");
    }

    @Override
    public Result<?> updateDictItem(SysDictItem item) {
        LambdaQueryWrapper<SysDictItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictItem::getDictId, item.getDictId())
                .eq(SysDictItem::getItemCode, item.getItemCode())
                .ne(SysDictItem::getItemId, item.getItemId());
        if (dictItemMapper.selectCount(wrapper) > 0) {
            return Result.fail("字典项编码已存在");
        }
        boolean success = dictItemMapper.updateById(item) > 0;
        return success ? Result.success(null) : Result.fail("修改字典项失败");
    }

    @Override
    public Result<?> deleteDictItem(Integer itemId) {
        boolean success = dictItemMapper.deleteById(itemId) > 0;
        return success ? Result.success(null) : Result.fail("删除字典项失败");
    }
}