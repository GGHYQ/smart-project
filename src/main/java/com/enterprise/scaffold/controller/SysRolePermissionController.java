package com.enterprise.scaffold.controller;

import org.springframework.web.bind.annotation.RestController;
import com.enterprise.scaffold.controller.ApiBaseController;

import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * <p>
 * 角色权限关联表 前端控制器
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "角色权限关联表管理", description = "角色权限关联表管理相关接口")
@RestController
public class SysRolePermissionController extends ApiBaseController {

}
