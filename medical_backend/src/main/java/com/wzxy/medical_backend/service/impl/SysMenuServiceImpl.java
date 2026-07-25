package com.wzxy.medical_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wzxy.medical_backend.common.Result;
import com.wzxy.medical_backend.entity.SysMenu;
import com.wzxy.medical_backend.entity.SysRoleMenu;
import com.wzxy.medical_backend.mapper.SysMenuMapper;
import com.wzxy.medical_backend.mapper.SysRoleMenuMapper;
import com.wzxy.medical_backend.service.ISysMenuService;
import com.wzxy.medical_backend.utils.UserContextUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {
    @Resource
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public Result<List<SysMenu>> getMenuTree() {
        // 查询所有菜单
        List<SysMenu> allMenu = this.list();
        // 组装树形结构，父ID=0为顶级菜单
        List<SysMenu> rootList = buildTree(allMenu, 0);
        return Result.success(rootList);
    }

    // 递归组装树形菜单
    private List<SysMenu> buildTree(List<SysMenu> all, Integer parentId) {
        List<SysMenu> res = new ArrayList<>();
        for (SysMenu menu : all) {
            if (menu.getParentId().equals(parentId)) {
                // 递归找子菜单
                menu.setChildren(buildTree(all, menu.getMenuId()));
                res.add(menu);
            }
        }
        return res;
    }

    @Override
    public Result<?> addMenu(SysMenu menu) {
        boolean save = this.save(menu);
        return save ? Result.success(null) : Result.fail("新增菜单失败");
    }

    @Override
    public Result<?> updateMenu(SysMenu menu) {
        // 不能把父菜单设为自己
        if (menu.getParentId().equals(menu.getMenuId())) {
            return Result.fail("不能将当前菜单作为父级菜单");
        }
        boolean update = this.updateById(menu);
        return update ? Result.success(null) : Result.fail("修改菜单失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteMenu(Integer menuId) {
        // 1. 判断是否存在子菜单，有子菜单不能直接删
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getParentId, menuId);
        long childCount = this.count(wrapper);
        if (childCount > 0) {
            return Result.fail("存在下级菜单，无法删除");
        }
        // 2. 删除角色-菜单关联数据
        LambdaQueryWrapper<SysRoleMenu> rmWrapper = new LambdaQueryWrapper<>();
        rmWrapper.eq(SysRoleMenu::getMenuId, menuId);
        sysRoleMenuMapper.delete(rmWrapper);
        //3. 删除菜单本身
        boolean del = this.removeById(menuId);
        return del ? Result.success(null) : Result.fail("删除菜单失败");
    }

    @Override
    public Result<List<SysMenu>> getCurrentUserMenuTree() {
        // 获取当前用户角色ID
        Integer roleId = UserContextUtil.getUser().getRoleId();
        
        // 查询所有启用的菜单
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysMenu::getStatus, 1).orderByAsc(SysMenu::getSort);
        List<SysMenu> allMenu = this.list(wrapper);
        
        // 管理员角色(role_id=1)直接返回全部菜单
        if (roleId != null && roleId == 1) {
            return Result.success(buildTree(allMenu, 0));
        }
        
        // 查询该角色拥有的所有菜单ID（仅含按钮/页面级别的菜单）
        List<Integer> menuIds = this.baseMapper.selectMenuIdsByRoleId(roleId);
        if (menuIds == null || menuIds.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        
        // 收集所有需要的菜单ID（包括祖先目录）
        Set<Integer> requiredIds = new HashSet<>(menuIds);
        for (SysMenu menu : allMenu) {
            if (menuIds.contains(menu.getMenuId())) {
                addAncestorIds(allMenu, menu.getParentId(), requiredIds);
            }
        }
        
        // 过滤出当前用户拥有的菜单（含祖先目录）
        List<SysMenu> userMenus = allMenu.stream()
                .filter(menu -> requiredIds.contains(menu.getMenuId()))
                .collect(Collectors.toList());
        return Result.success(buildTree(userMenus, 0));
    }
    
    /**
     * 递归向上追溯祖先菜单ID
     */
    private void addAncestorIds(List<SysMenu> allMenu, Integer parentId, Set<Integer> requiredIds) {
        if (parentId == 0 || requiredIds.contains(parentId)) return;
        for (SysMenu menu : allMenu) {
            if (menu.getMenuId().equals(parentId)) {
                requiredIds.add(parentId);
                addAncestorIds(allMenu, menu.getParentId(), requiredIds);
                break;
            }
        }
    }

    @Override
    public Result<List<String>> getCurrentUserPerms() {
        Integer roleId = UserContextUtil.getUser().getRoleId();
        // 管理员角色(role_id=1)返回所有权限标识
        if (roleId != null && roleId == 1) {
            List<String> allPerms = this.baseMapper.selectAllPerms();
            return Result.success(allPerms);
        }
        List<String> perms = this.baseMapper.selectPermsByRoleId(roleId);
        return Result.success(perms);
    }
}