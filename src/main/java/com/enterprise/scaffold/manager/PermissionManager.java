package com.enterprise.scaffold.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.enterprise.scaffold.common.enums.ResourceStatus;
import com.enterprise.scaffold.common.enums.RoleStatus;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysResourceMapper;
import com.enterprise.scaffold.mapper.custom.RolePermissionCustomMapper;
import com.enterprise.scaffold.model.entity.SysResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 权限管理通用manager
 * @date 2025/10/20 15:58:57
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionManager {

    private final RolePermissionCustomMapper rolePermissionCustomMapper;

    private final SysResourceMapper sysResourceMapper;

    /**
     * 查询用户拥有的资源
     *
     * @param userNo
     * @return
     */
    public List<SysResource> queryResourceListByUserNo(String userNo) {
        if (StringUtils.isBlank(userNo)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        // 查询用户拥有的资源 code
        List<String> resourceCodes = rolePermissionCustomMapper.listResourceCodesByUserNo(userNo, RoleStatus.ENABLE.getCode());
        if (resourceCodes == null || resourceCodes.isEmpty()) {
            return new ArrayList<>();
        }
        // 查询资源详情(生效)
        LambdaQueryWrapper<SysResource> resourceLambdaQueryWrapper = new LambdaQueryWrapper<>();
        resourceLambdaQueryWrapper.in(SysResource::getResourceCode, resourceCodes)
                .eq(SysResource::getStatus, ResourceStatus.VALID.getCode());
        return sysResourceMapper.selectList(resourceLambdaQueryWrapper);
    }
}
