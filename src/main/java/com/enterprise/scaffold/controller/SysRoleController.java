package com.enterprise.scaffold.controller;

import com.enterprise.scaffold.common.annotation.NoCheckPermission;
import com.enterprise.scaffold.common.result.PageResult;
import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.model.dto.form.RoleAddForm;
import com.enterprise.scaffold.model.dto.form.RoleEditForm;
import com.enterprise.scaffold.model.dto.form.RolePermissionsUpdateForm;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;
import com.enterprise.scaffold.service.ISysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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

    private final ISysRoleService sysRoleService;

    @Operation(summary = "获取角色分页列表")
    @GetMapping("/role/page")
    public Result<PageResult<RoleVo>> page(RoleQueryVo roleQueryVo) {
        return Result.success(PageResult.from(sysRoleService.page(roleQueryVo)));
    }

    @Operation(summary = "获取角色信息")
    @GetMapping("/role/queryById")
    public Result<RoleVo> queryById(@RequestParam("roleCode")
                                    @NotNull(message = "角色 id 不能为空")
                                    @Parameter(description = "用户ID")
                                    Long id) {
        return Result.success(sysRoleService.getById(id));
    }

    @Operation(summary = "获取角色信息")
    @GetMapping("/role/queryByRoleCode")
    public Result<RoleVo> queryByRoleCode(@RequestParam("roleCode")
                                          @NotBlank(message = "角色code 不能为空")
                                          @Parameter(description = "用户ID")
                                          String roleCode) {
        return Result.success(sysRoleService.getByRoleCode(roleCode));
    }

    @Operation(summary = "获取角色列表")
    @GetMapping("/role/list")
    public Result<List<RoleVo>> list() {
        return Result.success(sysRoleService.list());
    }


    @NoCheckPermission
    @Operation(summary = "获取下拉列表")
    @GetMapping("/role/optionList")
    public Result<List<RoleOptionVo>> optionList() {
        return Result.success(sysRoleService.optionList());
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
