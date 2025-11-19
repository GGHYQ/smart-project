package com.enterprise.scaffold.controller;

import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.model.dto.form.MenuAddForm;
import com.enterprise.scaffold.model.dto.form.MenuEditForm;
import com.enterprise.scaffold.model.dto.res.MenuResourceVo;
import com.enterprise.scaffold.service.ISysResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 资源表 前端控制器
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-28
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "资源表管理", description = "资源表管理相关接口")
@RestController
public class SysResourceController extends ApiBaseController {

    private final ISysResourceService sysResourceService;

    @Operation(summary = "获取菜单列表")
    @GetMapping("/menu/list")
    public Result<List<MenuResourceVo>> list() {
        List<MenuResourceVo> menuVoList = sysResourceService.listMenuResourceAll();
        return Result.success(menuVoList);
    }

    @Operation(summary = "新增菜单")
    @PostMapping("/menu/add")
    public Result<Boolean> addMenu(@RequestBody @Valid MenuAddForm menuForm) {
        return Result.success(sysResourceService.addResource(menuForm));
    }

    @Operation(summary = "编辑菜单")
    @PostMapping("/menu/edit")
    public Result<Boolean> editMenu(@RequestBody @Valid MenuEditForm menuForm) {
        return Result.success(sysResourceService.editResource(menuForm));
    }

    @Operation(summary = "删除菜单")
    @PostMapping("/menu/delete")
    public Result<Boolean> deleteMenu(@Parameter(description = "菜单 id") @RequestBody Long id) {
        return Result.success(sysResourceService.delResource(id));
    }
}
