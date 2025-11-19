package com.enterprise.scaffold.security.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.net.Ipv4Util;
import com.enterprise.scaffold.common.annotation.NoCheckPermission;
import com.enterprise.scaffold.common.result.Result;
import com.enterprise.scaffold.security.model.dto.req.LoginRequest;
import com.enterprise.scaffold.security.model.dto.res.LoginResponse;
import com.enterprise.scaffold.security.service.AuthService;
import com.enterprise.scaffold.utils.IPUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 认证控制器
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Tag(name = "用户认证", description = "用户认证相关接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @SaIgnore
    @Operation(summary = "用户登录", description = "用户登录获取访问令牌")
    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        String requestIp = IPUtils.getIpAddr(request);
        loginRequest.setIp(requestIp);
        LoginResponse response = authService.login(loginRequest);
        return Result.success("登录成功", response);
    }

    @SaIgnore
    @Operation(summary = "用户登出", description = "用户登出，清除令牌")
    @PostMapping("/auth/logout")
    public Result<String> logout() {
        authService.logout();
        return Result.success("登出成功");
    }

    @NoCheckPermission
    @Operation(summary = "刷新令牌", description = "使用刷新令牌获取新的访问令牌")
    @PostMapping("/auth/refresh")
    public Result<String> refreshToken(
            @Parameter(description = "刷新令牌") @RequestParam String refreshToken) {
        String newToken = authService.refreshToken(refreshToken);
        return Result.success("令牌刷新成功", newToken);
    }

    @NoCheckPermission
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @GetMapping("/auth/me")
    public Result<LoginResponse.UserInfo> getCurrentUser() {
        LoginResponse.UserInfo userInfo = authService.getCurrentUser();
        return Result.success("获取用户信息成功", userInfo);
    }

    @NoCheckPermission
    @Operation(summary = "验证令牌", description = "验证访问令牌是否有效")
    @PostMapping("/auth/validate")
    public Result<Boolean> validateToken(
            @Parameter(description = "访问令牌") @RequestParam String token) {
        boolean isValid = authService.validateToken(token);
        return Result.success("令牌验证完成", isValid);
    }
}