package com.enterprise.scaffold.manager;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysRolePermissionMapper;
import com.enterprise.scaffold.mapper.custom.RolePermissionCustomMapper;
import com.enterprise.scaffold.model.entity.SysRolePermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 角色权限关联表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRolePermissionManager extends ServiceImpl<SysRolePermissionMapper, SysRolePermission> {

    private final RolePermissionCustomMapper rolePermissionCustomMapper;

    public List<String> listPermissionByRoleCode(String roleCode) {
        if (StringUtils.isBlank(roleCode)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<SysRolePermission> rolePermissions = lambdaQuery().eq(SysRolePermission::getRoleCode, roleCode).list();
        if (CollectionUtils.isEmpty(rolePermissions)) {
            return new ArrayList<>();
        }
        return rolePermissions.stream().map(SysRolePermission::getResourceCode).toList();
    }


    public List<String> listPermissionByRoleId(Long roleId) {
        if (roleId == null) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<SysRolePermission> rolePermissions = lambdaQuery().eq(SysRolePermission::getId, roleId).list();
        if (CollectionUtils.isEmpty(rolePermissions)) {
            return new ArrayList<>();
        }
        return rolePermissions.stream().map(SysRolePermission::getResourceCode).toList();
    }


    public List<String> listPermissionByRoleCodes(List<String> roleCodes) {
        if (CollectionUtils.isEmpty(roleCodes)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<SysRolePermission> rolePermissions = lambdaQuery().in(SysRolePermission::getRoleCode, roleCodes).list();
        if (CollectionUtils.isEmpty(rolePermissions)) {
            return new ArrayList<>();
        }
        return rolePermissions.stream().map(SysRolePermission::getResourceCode).distinct().toList();
    }

    /**
     * 跟新角色权限
     * @param roleCode
     * @param resourceCodes
     * @return
     */
    public int updatePermissionByRoleCodes(String roleCode, List<String> resourceCodes) {
        // 先删除原有权限映射
        baseMapper.delete(lambdaQuery().eq(SysRolePermission::getRoleCode, roleCode));
        // 新增现有权限映射
        return rolePermissionCustomMapper.batchInsertRolePermission(roleCode, resourceCodes);
    }


}