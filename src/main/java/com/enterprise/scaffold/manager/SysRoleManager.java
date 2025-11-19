package com.enterprise.scaffold.manager;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysRolePermissionMapper;
import com.enterprise.scaffold.mapper.custom.RolePermissionCustomMapper;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.entity.SysRole;
import com.enterprise.scaffold.mapper.SysRoleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.scaffold.model.entity.SysRolePermission;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleManager extends ServiceImpl<SysRoleMapper, SysRole> {

    private final SysRolePermissionMapper sysRolePermissionMapper;

    private final RolePermissionCustomMapper rolePermissionCustomMapper;

    public SysRole getByRoleCode(String roleCode) {
        return baseMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, roleCode));
    }

    public SysRole getById(Long roleId) {
        return baseMapper.selectById(roleId);
    }


    public IPage<SysRole> page(RoleQueryVo roleQueryVo) {
        Page<SysRole> page = roleQueryVo.covertToPage();
        return lambdaQuery()
                .eq(StringUtils.isNotEmpty(roleQueryVo.getRoleCode()), SysRole::getRoleCode, roleQueryVo.getRoleCode())
                .eq(StringUtils.isNotEmpty(roleQueryVo.getRoleName()), SysRole::getRoleName, roleQueryVo.getRoleName())
                .page(page);
    }

    public List<SysRole> allRoles() {
        return list();
    }

    public List<String> allRoleCodes() {
        List<SysRole> list = lambdaQuery().select(SysRole::getRoleCode).orderByAsc(SysRole::getRoleCode).list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        return list.stream().map(SysRole::getRoleCode).collect(Collectors.toList());
    }

    public boolean createRole(SysRole sysRole) {
        sysRole.setId(null);
        return save(sysRole);
    }

    public boolean updateRole(SysRole sysRole) {
        if (sysRole == null || sysRole.getId() == null || sysRole.getId() == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return updateById(sysRole);
    }


    public List<String> listPermissionByRoleId(Long roleId) {
        if (roleId == null) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<String> rolePermissions = rolePermissionCustomMapper.listResourceCodesByRoleId(roleId);
        if (CollectionUtils.isEmpty(rolePermissions)) {
            return new ArrayList<>();
        }
        return rolePermissions;
    }

    public List<String> listPermissionByRoleCode(String roleCode) {
        if (StringUtils.isBlank(roleCode)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        LambdaQueryWrapper<SysRolePermission> sysRolePermissionLambdaQueryWrapper = new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleCode, roleCode);
        List<SysRolePermission> rolePermissions = sysRolePermissionMapper.selectList(sysRolePermissionLambdaQueryWrapper);
        if (CollectionUtils.isEmpty(rolePermissions)) {
            return new ArrayList<>();
        }
        return rolePermissions.stream().map(SysRolePermission::getResourceCode).distinct().collect(Collectors.toList());
    }


    /**
     * 更新角色权限
     *
     * @param roleCode
     * @param resourceCodes
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public int updatePermissionsByRoleCode(String roleCode, List<String> resourceCodes) {
        // 先删除原有权限映射
        LambdaQueryWrapper<SysRolePermission> deleteRoleQueryWrapper = new QueryWrapper<SysRolePermission>().lambda().eq(SysRolePermission::getRoleCode, roleCode);
        int delete = sysRolePermissionMapper.delete(deleteRoleQueryWrapper);
        log.debug("[updatePermissionByRoleCodes] roleCode:{}, 已删除：{} 条现有权限", roleCode, delete);
        if (CollectionUtils.isNotEmpty(resourceCodes)) {
            // 新增现有权限映射
            return rolePermissionCustomMapper.batchInsertRolePermission(roleCode, resourceCodes, StringUtils.trimToEmpty(StpUtil.getLoginIdAsString()));
        }
        return 0;
    }


}