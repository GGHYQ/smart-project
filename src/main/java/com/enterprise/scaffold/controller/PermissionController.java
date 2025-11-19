package com.enterprise.scaffold.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.common.annotation.NoCheckPermission;
import com.enterprise.scaffold.common.result.PageResult;
import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.model.convert.SysUserConvert;
import com.enterprise.scaffold.model.dto.form.UserCreateForm;
import com.enterprise.scaffold.model.dto.form.UserUpdateForm;
import com.enterprise.scaffold.model.dto.req.UserPageQueryRequest;
import com.enterprise.scaffold.model.dto.res.MenuVo;
import com.enterprise.scaffold.model.dto.res.UserVO;
import com.enterprise.scaffold.service.IPermissionService;
import com.enterprise.scaffold.service.ISysRoleService;
import com.enterprise.scaffold.service.impl.SysResourceServiceImpl;
import com.enterprise.scaffold.service.impl.SysUserServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "授权控制器", description = "授权相关接口")
@RestController
public class PermissionController extends ApiBaseController {

    private final IPermissionService permissionService;

    private final ISysRoleService sysRoleService;

    @NoCheckPermission
    @Operation(summary = "获取用户已授权菜单")
    @GetMapping("/permission/menuList")
    public Result<List<MenuVo>> list(){
        List<MenuVo> menuVoList = permissionService.listMenuByLogin();
        return Result.success(menuVoList);
    }

    @NoCheckPermission
    @Operation(summary = "获取角色权限编码列表")
    @GetMapping("/permission/rolePermission")
    public Result<List<String>> rolePermissions(@Parameter(description = "角色ID")Long id, @Parameter(description = "角色编号") String roleCode) {
        return Result.success(sysRoleService.queryRolePermissions(id , roleCode));
    }

}
