package com.enterprise.scaffold.controller;

import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.model.dto.form.MenuAddForm;
import com.enterprise.scaffold.model.dto.form.MenuEditForm;
import com.enterprise.scaffold.model.dto.res.MenuResourceVo;
import com.enterprise.scaffold.service.MenuService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 权限表 前端控制器
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */

@Slf4j
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "菜单管理相关接口")
@RestController
public class MenuController extends ApiBaseController {

    private final MenuService menuService;

    @GetMapping("/menu/list")
    public Result<List<MenuResourceVo>> list() {
        List<MenuResourceVo> menuVoList = menuService.listMenuResourceAll();
        return Result.success(menuVoList);
    }

    @PostMapping("/menu/add")
    public Result<Boolean> addMenu(@RequestBody MenuAddForm menuForm) {
        return Result.success(menuService.addResource(menuForm));
    }

    @PostMapping("/menu/edit")
    public Result<Boolean> editMenu(@RequestBody MenuEditForm menuForm) {
        return Result.success(menuService.editResource(menuForm));
    }


    @PostMapping("/menu/delete")
    public Result<Boolean> deleteMenu(@RequestBody Long id) {
        return Result.success(menuService.delResource(id));
    }

}
