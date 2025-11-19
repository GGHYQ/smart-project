package com.enterprise.scaffold.security.data;

import com.enterprise.scaffold.security.model.dto.LoginUserInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * @author hu
 * @version 1.0
 * @description 当前登录用户信息
 * @date 2025/10/20 22:44:46
 */
@Slf4j
public class CurrentUserData {

    private static final ThreadLocal<LoginUserInfo> LOGIN_USER_INFO_LOCAL = new ThreadLocal<>();

    public static void setLoginUserInfo(LoginUserInfo requestUser) {
        LOGIN_USER_INFO_LOCAL.set(requestUser);
    }

    public static LoginUserInfo getLoginUserInfo() {
        return LOGIN_USER_INFO_LOCAL.get();
    }

    public static String getLoginUserNo() {
        LoginUserInfo loginUserInfo = getLoginUserInfo();
        return null == loginUserInfo ? null : loginUserInfo.getUserNo();
    }


    public static void remove() {
        LOGIN_USER_INFO_LOCAL.remove();
    }
}
