package com.enterprise.scaffold.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.common.result.PageResult;
import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.model.convert.SysUserConvert;
import com.enterprise.scaffold.model.dto.SysUserDTO;
import com.enterprise.scaffold.model.dto.form.UserCreateForm;
import com.enterprise.scaffold.model.dto.req.UserPageQueryRequest;
import com.enterprise.scaffold.model.dto.form.UserUpdateForm;
import com.enterprise.scaffold.model.dto.res.MenuVo;
import com.enterprise.scaffold.model.dto.res.UserVO;
import com.enterprise.scaffold.service.MenuService;
import com.enterprise.scaffold.service.SysUserService;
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
@Tag(name = "用户表管理", description = "用户表管理相关接口")
@RestController
public class SysUserController extends ApiBaseController {

    private final SysUserService userService;

    private final MenuService menuService;

    @Operation(summary = "获取用户菜单")
    @GetMapping("/user/menuList")
    public Result<List<MenuVo>> list(){
        List<MenuVo> menuVoList = menuService.listMenuByLogin();
        return Result.success(menuVoList);
    }

    @Operation(summary = "获取用户列表")
    @GetMapping("/user/page")
    public Result<PageResult<UserVO>> getUserList(UserPageQueryRequest userPageQuery) {
        IPage<UserVO> page = userService.page(userPageQuery);
        return Result.success("查询成功", PageResult.from(page));
    }

    @Operation(summary = "根据ID获取用户详情")
    @GetMapping("/user/{id}")
    public Result<UserVO> getUserById(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success("查询成功", SysUserConvert.INSTANCE.dto2VO(userService.queryById(id)));
    }

    @Operation(summary = "创建用户")
    @PostMapping("/user/add")
    public Result<Boolean> createUser(@RequestBody @Valid UserCreateForm userCreateForm) {
        return Result.success(userService.createUser(userCreateForm));
    }

    @Operation(summary = "更新用户")
    @PostMapping("/user/update")
    public Result<Boolean> updateUser(@RequestBody @Valid UserUpdateForm userUpdateForm) {
        return Result.success(userService.updateUser(userUpdateForm));
    }

    @Operation(summary = "启用用户")
    @PostMapping("/user/enable/{id}")
    public Result<Boolean> enableUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.enableUserAccount(id));
    }

    @Operation(summary = "禁用用户")
    @PostMapping("/user/disable/{id}")
    public Result<Boolean> disableUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.disableUserAccount(id));
    }
}
