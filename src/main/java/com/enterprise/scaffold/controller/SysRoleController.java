package com.enterprise.scaffold.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.common.result.PageResult;
import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.model.dto.form.RoleAddForm;
import com.enterprise.scaffold.model.dto.form.RoleEditForm;
import com.enterprise.scaffold.model.dto.form.RolePermissionsUpdateForm;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;
import com.enterprise.scaffold.model.entity.SysRole;
import com.enterprise.scaffold.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.enterprise.scaffold.controller.ApiBaseController;

import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

/**
 * <p>
 * 角色表 前端控制器
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "角色表管理", description = "角色管理相关接口")
@RestController
public class SysRoleController extends ApiBaseController {

    private final SysRoleService sysRoleService;

    @Operation(summary = "获取角色分页列表")
    @GetMapping("/role/page")
    public Result<PageResult<RoleVo>> page(RoleQueryVo roleQueryVo) {
        return Result.success(PageResult.from(sysRoleService.page(roleQueryVo)));
    }

    @Operation(summary = "获取角色列表")
    @GetMapping("/role/list")
    public Result<List<RoleVo>> list() {
        return Result.success(sysRoleService.list());
    }


    @Operation(summary = "获取下拉列表")
    @GetMapping("/role/optionList")
    public Result<List<RoleOptionVo>> optionList() {
        return Result.success(sysRoleService.optionList());
    }

    @Operation(summary = "获取角色权限编码列表")
    @GetMapping("/role/permissions")
    public Result<List<String>> rolePermissions(@Parameter(description = "角色ID")Long id, @Parameter(description = "角色编号") String roleCode) {
        return Result.success(sysRoleService.queryRolePermissions(id , roleCode));
    }

    @Operation(summary = "新增角色")
    @PostMapping("/role/add")
    public Result<Boolean> addRole(@RequestBody @Valid RoleAddForm roleAddForm) {
        return Result.success(sysRoleService.addRole(roleAddForm));
    }
    @Operation(summary = "编辑角色")
    @PostMapping("/role/edit")
    public Result<Boolean> editRole(@RequestBody @Valid RoleEditForm roleEditForm) {
        return Result.success(sysRoleService.editRole(roleEditForm));
    }
    @Operation(summary = "更新角色权限")
    @PostMapping("/role/updatePermissions")
    public Result<Boolean> updateRolePermissions(@RequestBody @Valid RolePermissionsUpdateForm rolePermissionsUpdateForm) {
        return Result.success(sysRoleService.updateRolePermissions(rolePermissionsUpdateForm));
    }

}
