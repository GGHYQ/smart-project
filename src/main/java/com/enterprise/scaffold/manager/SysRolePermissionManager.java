package com.enterprise.scaffold.manager;

import com.enterprise.scaffold.common.enums.ResourceStatus;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.model.entity.SysRolePermission;
import com.enterprise.scaffold.mapper.SysRolePermissionMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.scaffold.model.dto.UserResourceDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class SysRolePermissionManager extends ServiceImpl<SysRolePermissionMapper, SysRolePermission>{

    public List<String> listPermissionByRoleCode(String roleCode) {
        if(StringUtils.isBlank(roleCode)){
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<SysRolePermission> rolePermissions = lambdaQuery().eq(SysRolePermission::getRoleCode, roleCode).list();
        if(CollectionUtils.isEmpty(rolePermissions)){
            return new ArrayList<>();
        }
        return rolePermissions.stream().map(SysRolePermission::getResourceCode).toList();
    }


    public List<String> listPermissionByRoleCode(List<String> roleCodes) {
        if(CollectionUtils.isEmpty(roleCodes)){
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<SysRolePermission> rolePermissions = lambdaQuery().in(SysRolePermission::getRoleCode, roleCodes).list();
        if(CollectionUtils.isEmpty(rolePermissions)){
            return new ArrayList<>();
        }
        return rolePermissions.stream().map(SysRolePermission::getResourceCode).distinct().toList();
    }





}