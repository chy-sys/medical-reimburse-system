// com.wzxy.medical_backend.controller.SysDictController
package com.wzxy.medical_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wzxy.medical_backend.common.RequiresPermissions;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysDict;
import com.wzxy.medical_backend.entity.SysDictItem;
import com.wzxy.medical_backend.service.ISysDictService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/dict")
public class SysDictController {
    @Resource
    private ISysDictService dictService;

    @GetMapping("/page")
    @RequiresPermissions("sys:dict:list")
    public Result<Page<SysDict>> getDictPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String dictName
    ) {
        return dictService.getDictPage(pageNum, pageSize, dictName);
    }

    @GetMapping("/items/{dictId}")
    public Result<List<SysDictItem>> getDictItemsByDictId(@PathVariable Integer dictId) {
        return dictService.getDictItemsByDictId(dictId);
    }

    @GetMapping("/items/code/{dictCode}")
    public Result<List<SysDictItem>> getDictItemsByDictCode(@PathVariable String dictCode) {
        return dictService.getDictItemsByDictCode(dictCode);
    }

    @PostMapping
    @RequiresPermissions("sys:dict:add")
    public Result<?> addDict(@RequestBody SysDict dict) {
        return dictService.addDict(dict);
    }

    @PutMapping
    @RequiresPermissions("sys:dict:edit")
    public Result<?> updateDict(@RequestBody SysDict dict) {
        return dictService.updateDict(dict);
    }

    @DeleteMapping("/{dictId}")
    @RequiresPermissions("sys:dict:delete")
    public Result<?> deleteDict(@PathVariable Integer dictId) {
        return dictService.deleteDict(dictId);
    }

    @PostMapping("/item")
    @RequiresPermissions("sys:dict:add")
    public Result<?> addDictItem(@RequestBody SysDictItem item) {
        return dictService.addDictItem(item);
    }

    @PutMapping("/item")
    @RequiresPermissions("sys:dict:edit")
    public Result<?> updateDictItem(@RequestBody SysDictItem item) {
        return dictService.updateDictItem(item);
    }

    @DeleteMapping("/item/{itemId}")
    @RequiresPermissions("sys:dict:delete")
    public Result<?> deleteDictItem(@PathVariable Integer itemId) {
        return dictService.deleteDictItem(itemId);
    }
}