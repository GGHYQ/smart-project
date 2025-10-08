package com.enterprise.scaffold.security.service.impl;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.enterprise.scaffold.common.constant.Constant;
import com.enterprise.scaffold.common.enums.UserStatus;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.manager.SysRolePermissionManager;
import com.enterprise.scaffold.manager.SysUserRoleManager;
import com.enterprise.scaffold.model.dto.UserResourceDTO;
import com.enterprise.scaffold.model.entity.SysUser;
import com.enterprise.scaffold.manager.SysUserManager;
import com.enterprise.scaffold.security.model.dto.req.LoginRequest;
import com.enterprise.scaffold.security.model.dto.res.LoginResponse;
import com.enterprise.scaffold.security.service.AuthService;
import com.enterprise.scaffold.utils.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 认证服务实现类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserManager userManager;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    private final SysUserRoleManager sysUserRoleManager;

    private final SysRolePermissionManager sysRolePermissionManager;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 参数验证
        if (StringUtils.isBlank(loginRequest.getUserNo()) || StringUtils.isBlank(loginRequest.getPassword())) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }

        // 查询用户
        SysUser user = userManager.getUserByUserNo(loginRequest.getUserNo());
        if (user == null) {
            log.warn("用户登录失败 - 用户不存在: {}", loginRequest.getUserNo());
            throw new BusinessException(ResultCode.LOGIN_FAILED.getCode(), "用户名或密码错误");
        }

        // 验证账户状态
        if (UserStatus.INVALID.match(user.getStatus())) {
            log.warn("用户登录失败 - 账户被禁用: {}", loginRequest.getUserNo());
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        // 验证账户是否被锁定
        if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
            log.warn("用户登录失败 - 账户被锁定: {}", loginRequest.getUserNo());
            throw new BusinessException(ResultCode.ACCOUNT_LOCKED);
        }

        // 验证密码
        if (!bCryptPasswordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            // 增加登录失败次数
            int failCount = user.getLoginFailCount() == null ? 1 : user.getLoginFailCount() + 1;
            user.setLoginFailCount(failCount);
            userManager.increaseLoginFailCount(user.getId(), failCount);
            log.warn("用户登录失败 - 密码错误: {}, 失败次数: {}", loginRequest.getUserNo(), failCount);
            // 如果失败次数超过5次，锁定账户30分钟
            if (failCount >= 5) {
                user.setLockTime(LocalDateTime.now().plusMinutes(30));
                log.warn("用户登录失败次数过多，账户被锁定: {}", loginRequest.getUserNo());
            }
            throw new BusinessException(ResultCode.LOGIN_FAILED.getCode(), "用户名或密码错误");
        }

        // 登录成功，清除失败记录
        userManager.resetLoginFailCount(user.getId());
        userManager.updateLastLoginInfo(user.getId(), LocalDateTime.now(), getClientIpAddress());

        // Sa-Token登录
        StpUtil.login(user.getUserNo());

        // 构建响应
        LoginResponse loginResponse = gennerateLoginResponse(user);

        // 设置用户信息到Session
        StpUtil.getSession().set(SaSession.USER, loginResponse.getUserInfo());
        log.info("用户登录成功: {}", loginRequest.getUserNo());
        return loginResponse;
    }

    LoginResponse gennerateLoginResponse(SysUser user) {
        LoginResponse response = new LoginResponse();
        response.setAccessToken(StpUtil.getTokenValue());
        response.setExpiresIn(StpUtil.getTokenTimeout());
//        response.setRefreshToken(generateRefreshToken(user.getId())); // 生成刷新 token todo

        // 构建用户信息
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUserNo(user.getUserNo());
        userInfo.setUserName(user.getUserName());
        userInfo.setEmail(user.getEmail());
        userInfo.setAvatar(user.getAvatar());
//        userInfo.setPermissions(getUserPermissions(user.getUserNo()));
//        userInfo.setRoles(getUserRoles(user.getUserNo()));
        response.setUserInfo(userInfo);
        return response;
    }


    @Override
    public void logout() {
        String userNo = StpUtil.getLoginIdAsString();
        StpUtil.logout();
        log.info("用户登出成功: {}", userNo);
    }

    @Override
    public String refreshToken(String refreshToken) {
        // TODO: 实现刷新令牌逻辑
        if (!validateRefreshToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        
        // 重新生成访问令牌
        return StpUtil.getTokenValue();
    }

    @Override
    public LoginResponse.UserInfo getCurrentUser() {
        return (LoginResponse.UserInfo)StpUtil.getSession().get(SaSession.USER);
    }

    @Override
    public boolean validateToken(String token) {
        try {
            return StringUtils.equals(StpUtil.getTokenValue(), token);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 生成刷新令牌
     */
    private String generateRefreshToken(Long userId) {
        // TODO: 实现刷新令牌生成逻辑
        return "refresh_" + IdGenerator.nextUUID();
    }

    /**
     * 验证刷新令牌
     */
    private boolean validateRefreshToken(String refreshToken) {
        // TODO: 实现刷新令牌验证逻辑
        return StringUtils.isNotBlank(refreshToken) && refreshToken.startsWith("refresh_");
    }

//    /**
//     * 获取用户权限列表
//     */
//    private List<UserResourceDTO> getUserPermissions(String userNo) {
//        return sysRolePermissionManager.listUserRoleResourceByUserNo(userNo);
//    }

    /**
     * 获取用户角色列表
     */
    private List<String> getUserRoles(String userNo) {
        return sysUserRoleManager.queryRoleCodeListByUserNo(userNo);
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress() {
        // TODO: 实现IP地址获取逻辑
        return "127.0.0.1";
    }
}