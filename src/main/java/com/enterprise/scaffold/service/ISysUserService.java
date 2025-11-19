package com.enterprise.scaffold.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.model.dto.SysUserDTO;
import com.enterprise.scaffold.model.dto.form.UserCreateForm;
import com.enterprise.scaffold.model.dto.form.UserUpdateForm;
import com.enterprise.scaffold.model.dto.req.UserPageQueryRequest;
import com.enterprise.scaffold.model.dto.res.UserVO;
import com.enterprise.scaffold.security.model.dto.LoginUserInfo;
import jakarta.validation.constraints.NotNull;

/**
 * @author hu
 * @version 1.0
 * @description 用户服务接口
 * @date 2025/10/19 21:07:45
 */
public interface ISysUserService {

    IPage<UserVO> page(@NotNull UserPageQueryRequest userPageQuery);

    SysUserDTO queryById(@NotNull Long userId);

    LoginUserInfo queryLoginInfoByUserNo(String userNo);

    void createUser(@NotNull UserCreateForm userCreateForm);

    void updateUser(@NotNull UserUpdateForm userUpdateForm);

    void enableUserAccount(@NotNull Long userId);

    void disableUserAccount(@NotNull Long userId);
}
