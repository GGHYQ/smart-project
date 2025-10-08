package com.enterprise.scaffold.security.service;

import com.enterprise.scaffold.security.model.dto.req.LoginRequest;
import com.enterprise.scaffold.security.model.dto.res.LoginResponse;

/**
 * 认证服务接口
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
public interface AuthService {

    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 刷新令牌
     * 
     * @param refreshToken 刷新令牌
     * @return 新的访问令牌
     */
    String refreshToken(String refreshToken);

    /**
     * 获取当前用户信息
     * 
     * @return 用户信息
     */
    LoginResponse.UserInfo getCurrentUser();

    /**
     * 验证令牌
     * 
     * @param token 令牌
     * @return 是否有效
     */
    boolean validateToken(String token);
}