package com.enterprise.scaffold.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.manager.SysRoleManager;
import com.enterprise.scaffold.manager.SysUserManager;
import com.enterprise.scaffold.model.convert.SysUserConvert;
import com.enterprise.scaffold.model.convert.SysUserRoleConvert;
import com.enterprise.scaffold.model.dto.SysUserDTO;
import com.enterprise.scaffold.model.dto.UserRoleDTO;
import com.enterprise.scaffold.model.dto.form.UserCreateForm;
import com.enterprise.scaffold.model.dto.form.UserUpdateForm;
import com.enterprise.scaffold.model.dto.req.UserPageQueryRequest;
import com.enterprise.scaffold.model.dto.res.UserVO;
import com.enterprise.scaffold.model.entity.SysUser;
import com.enterprise.scaffold.security.model.dto.LoginUserInfo;
import com.enterprise.scaffold.service.ISysUserService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
public class SysUserServiceImpl implements ISysUserService {

    private final SysUserManager sysUserManager;

    private final SysRoleManager sysRoleManager;

    @Override
    public IPage<UserVO> page(@NotNull UserPageQueryRequest userPageQuery) {
        Page<SysUser> page = sysUserManager.page(userPageQuery);
        IPage<UserVO> convertPage = page.convert(SysUserConvert.INSTANCE::entity2VO);
        // 完善用户角色信息
        if (convertPage != null && CollectionUtils.isNotEmpty(convertPage.getRecords())) {
            // 查询用户角色信息
            List<String> userNoList = convertPage.getRecords().stream().map(UserVO::getUserNo).collect(Collectors.toList());
            List<UserRoleDTO> userRoles = sysUserManager.queryRoleListByUserNos(userNoList , null);
            if (CollectionUtils.isNotEmpty(userRoles)) {
                // 分组匹配到对应 user
                Map<String, List<UserRoleDTO>> roleGroups = userRoles.stream().collect(Collectors.groupingBy(UserRoleDTO::getUserNo));
                convertPage.getRecords().forEach(user -> {
                    List<UserRoleDTO> userRoleDTOS = roleGroups.get(user.getUserNo());
                    if (CollectionUtils.isNotEmpty(userRoleDTOS)) {
                        // 赋值
                        user.setRoleList(SysUserRoleConvert.INSTANCE.userRoleDTO2RoleOptionVo(userRoleDTOS));
                    }
                });
            }
        }
        return convertPage;
    }

    @Override
    public SysUserDTO queryById(@NotNull Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return SysUserConvert.INSTANCE.entity2DTO(sysUserManager.getById(userId));
    }

    @Override
    public LoginUserInfo queryLoginInfoByUserNo(String userNo) {
        if(userNo == null){
            return null;
        }
        SysUser sysUser = sysUserManager.getUserByUserNo(userNo);
        if (sysUser == null) {
            return null;
        }
        return SysUserConvert.INSTANCE.entity2LoginUserInfo(sysUser);
    }

    @Override
    public void createUser(@NotNull UserCreateForm userCreateForm) {
        SysUser sysUser = SysUserConvert.INSTANCE.userCreateForm2Entity(userCreateForm);
        // 临时密码设置为账号
        sysUser.setPassword(userCreateForm.getUserNo());
        // 检测手机号是否已存在
        if(sysUserManager.isPhoneExists(userCreateForm.getPhone())){
            throw new BusinessException(ResultCode.DATA_EXISTS.getCode(), "手机号已被其他账号注册");
        }
        // 检测邮箱是否已存在
        if(sysUserManager.isEmailExists(userCreateForm.getEmail())){
            throw new BusinessException(ResultCode.DATA_EXISTS.getCode(), "邮箱已被其他账号注册");
        }
        boolean result = sysUserManager.createUser(sysUser);
        if (!result || CollectionUtils.isEmpty(userCreateForm.getRoleCodes())) {
            return;
        }
        // 过滤不存在的角色 code
        userCreateForm.getRoleCodes().retainAll(sysRoleManager.allRoleCodes());
        // 创建用户角色关联关系
        sysUserManager.batchSaveRoles(sysUser.getUserNo(), userCreateForm.getRoleCodes());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(@NotNull UserUpdateForm userUpdateForm) {
        if (userUpdateForm.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        SysUser updateUser = SysUserConvert.INSTANCE.userUpdateForm2Entity(userUpdateForm);
        sysUserManager.updateUser(updateUser);
        // 更新用户角色
        if(CollectionUtils.isEmpty(userUpdateForm.getRoleCodes())){
            sysUserManager.deleteByUserNo(userUpdateForm.getUserNo());
            return;
        }
        List<String> newRoles = userUpdateForm.getRoleCodes().stream().distinct().collect(Collectors.toList());
        List<String> oldRoles = sysUserManager.queryRoleCodeListByUserNo(userUpdateForm.getUserNo());
        // 新老角色是否一致 false 不一致
        boolean change =  oldRoles.size() != newRoles.size() || newRoles.retainAll(oldRoles);
        // 与原有角色列表不一致
        if(change){
            sysUserManager.deleteByUserNo(userUpdateForm.getUserNo());
            sysUserManager.batchSaveRoles(userUpdateForm.getUserNo(), userUpdateForm.getRoleCodes().stream().distinct().collect(Collectors.toList()));
        }
    }

    /**
     * 启用账号
     *
     * @param userId 用户表 id
     */
    @Override
    public void enableUserAccount(@NotNull Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        sysUserManager.enableUserAccount(userId);
    }

    /**
     * 禁用账号 用户表 id
     *
     * @param userId
     */
    @Override
    public void disableUserAccount(@NotNull Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        sysUserManager.disableUserAccount(userId);
    }


}