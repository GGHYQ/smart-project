package com.enterprise.scaffold.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.manager.SysUserManager;
import com.enterprise.scaffold.model.convert.SysUserConvert;
import com.enterprise.scaffold.model.dto.SysUserDTO;
import com.enterprise.scaffold.model.dto.form.UserCreateForm;
import com.enterprise.scaffold.model.dto.req.UserPageQueryRequest;
import com.enterprise.scaffold.model.dto.form.UserUpdateForm;
import com.enterprise.scaffold.model.dto.res.UserVO;
import com.enterprise.scaffold.model.entity.SysUser;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserManager sysUserManager;

    public IPage<UserVO> page(@NotNull UserPageQueryRequest userPageQuery) {
        Page<SysUser> page = sysUserManager.page(userPageQuery);
        return page.convert(SysUserConvert.INSTANCE::entity2VO);
    }

    public SysUserDTO queryById(@NotNull Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return SysUserConvert.INSTANCE.entity2DTO(sysUserManager.getById(userId));
    }

    public boolean createUser(@NotNull UserCreateForm userCreateForm) {
        SysUser sysUser = SysUserConvert.INSTANCE.userCreateForm2Entity(userCreateForm);
        // 临时密码设置为账号
        sysUser.setPassword(userCreateForm.getUserNo());
        return sysUserManager.createUser(sysUser);
    }

    public boolean updateUser(@NotNull UserUpdateForm userUpdateForm) {
        if (userUpdateForm.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        SysUser sysUser = SysUserConvert.INSTANCE.userUpdateForm2Entity(userUpdateForm);
        return sysUserManager.updateUser(sysUser);
    }

    /**
     * 启用账号
     * @param userId
     * @return
     */
    public boolean enableUserAccount(@NotNull Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return sysUserManager.enableUserAccount(userId);
    }

    /**
     * 禁用账号
     * @param userId
     * @return
     */
    public boolean disableUserAccount(@NotNull Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return sysUserManager.disableUserAccount(userId);
    }


}