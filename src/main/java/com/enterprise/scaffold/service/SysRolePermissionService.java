package com.enterprise.scaffold.service;

import com.enterprise.scaffold.manager.SysRolePermissionManager;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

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
public class SysRolePermissionService {

    private final SysRolePermissionManager sysRolePermissionManager;

}