package com.enterprise.scaffold.manager;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.scaffold.common.enums.ResourceStatus;
import com.enterprise.scaffold.common.enums.UserStatus;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysUserMapper;
import com.enterprise.scaffold.mapper.SysUserRoleMapper;
import com.enterprise.scaffold.mapper.custom.RolePermissionCustomMapper;
import com.enterprise.scaffold.mapper.custom.SysUserRoleCustomMapper;
import com.enterprise.scaffold.model.dto.UserRoleDTO;
import com.enterprise.scaffold.model.dto.req.UserPageQueryRequest;
import com.enterprise.scaffold.model.entity.SysUser;
import com.enterprise.scaffold.model.entity.SysUserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
public class SysUserManager extends ServiceImpl<SysUserMapper, SysUser>{

    private final RolePermissionCustomMapper rolePermissionCustomMapper;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysUserRoleCustomMapper sysUserRoleCustomMapper;

    /**
     * 根据用户ID获取用户信息（带缓存）
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    @Cacheable(value = "user", key = "#userId")
    public SysUser getUserById(Long userId) {
        log.debug("从数据库获取用户信息 - 用户ID: {}", userId);
        return baseMapper.selectById(userId);
    }

    /**
     * 根据用户名获取用户信息（带缓存）
     *
     * @param userNo 账号
     * @return 用户信息
     */
    @Cacheable(value = "user", key = "'user_no:'+ #userNo", unless="#result == null")
    public SysUser getUserByUserNo(String userNo) {
        log.debug("从数据库获取用户信息 - 用户名: {}", userNo);
        return lambdaQuery().eq(SysUser::getUserNo, userNo).one();
    }

    /**
     * 根据邮箱获取用户信息
     *
     * @param email 邮箱
     * @return 用户信息
     */
    public SysUser getUserByEmail(String email) {
        log.debug("从数据库获取用户信息 - 邮箱: {}", email);
        return lambdaQuery().eq(SysUser::getEmail, email).one();
    }

    /**
     * 根据手机号获取用户信息
     *
     * @param phone 手机号
     * @return 用户信息
     */
    public SysUser getUserByPhone(String phone) {
        log.debug("从数据库获取用户信息 - 手机号: {}", phone);
        return lambdaQuery().eq(SysUser::getPhone, phone).one();
    }

    /**
     * 创建用户
     *
     * @param sysUser 用户信息
     * @return 是否创建成功
     */
    public boolean createUser(SysUser sysUser) {
        log.debug("创建用户 - 用户名: {}", sysUser.getUserName());
        sysUser.setId(null);
        if(StringUtils.isBlank(sysUser.getPassword())){
            sysUser.setPassword(sysUser.getUserNo());
        }
        sysUser.setPassword(bCryptPasswordEncoder.encode(sysUser.getPassword()));
        return save(sysUser);
    }

    /**
     * 更新用户信息（清除缓存）
     *
     * @param sysUser 用户信息
     * @return 是否更新成功
     */
    @CacheEvict(value = "user", allEntries = true)
    public void updateUser(SysUser sysUser) {
        if(sysUser.getId() == null || sysUser.getId() == 0){
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        log.debug("更新用户信息 - 用户ID: {}", sysUser.getId());
        sysUser.setUserNo(null);
        sysUser.setPassword(null);
        updateById(sysUser);
    }

    /**
     * 启用用户
     * @param userId
     * @return
     */
    @CacheEvict(value = "user", allEntries = true)
    public void enableUserAccount(Long userId) {
        log.debug("启用用户 - 用户ID: {}", userId);
        lambdaUpdate().set(SysUser::getStatus, UserStatus.ENABLE.getCode())
                .eq(SysUser::getId, userId).update();
    }

    /**
     * 禁用用户
     * @param userId
     * @return
     */
    @CacheEvict(value = "user", allEntries = true)
    public void disableUserAccount(Long userId) {
        log.debug("禁用用户 - 用户ID: {}", userId);
        lambdaUpdate().set(SysUser::getStatus, UserStatus.DISABLE.getCode())
                .eq(SysUser::getId, userId).update();
    }

    /**
     * 检查邮箱是否存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    public boolean isEmailExists(String email) {
        return getUserByEmail(email) != null;
    }

    /**
     * 检查手机号是否存在
     *
     * @param phone 手机号
     * @return 是否存在
     */
    public boolean isPhoneExists(String phone) {
        return getUserByPhone(phone) != null;
    }

    /**
     * 批量获取用户信息
     *
     * @param userIds 用户ID列表
     * @return 用户信息列表
     */
    public List<SysUser> getUsersByIds(List<Long> userIds) {
        log.debug("批量获取用户信息 - 用户数量: {}", userIds.size());
        return listByIds(userIds);
    }

    /**
     * 更新用户最后登录信息
     *
     * @param userId 用户ID
     * @param loginTime 登录时间
     * @param loginIp 登录IP
     */
    @CacheEvict(value = "user", key = "#userId")
    public void updateLastLoginInfo(Long userId, LocalDateTime loginTime, String loginIp) {
        log.debug("更新用户最后登录信息 - 用户ID: {}, IP: {}", userId, loginIp);
        SysUser user = new SysUser();
        user.setId(userId);
        user.setLastLoginTime(loginTime);
        user.setLastLoginIp(loginIp);
        baseMapper.updateById(user);
    }

    /**
     * 重置用户登录失败次数
     *
     * @param userId 用户ID
     */
    @CacheEvict(value = "user", key = "#userId")
    public void resetLoginFailCount(Long userId) {
        log.debug("重置用户登录失败次数 - 用户ID: {}", userId);
        SysUser user = new SysUser();
        user.setId(userId);
        user.setLoginFailCount(0);
        user.setLockTime(null);
        baseMapper.updateById(user);
    }

    /**
     * 增加用户登录失败次数
     *
     * @param userId 用户ID
     * @param failCount 失败次数
     */
    @CacheEvict(value = "user", key = "#userId")
    public void increaseLoginFailCount(Long userId, Integer failCount) {
        log.debug("增加用户登录失败次数 - 用户ID: {}, 失败次数: {}", userId, failCount);
        SysUser user = new SysUser();
        user.setId(userId);
        user.setLoginFailCount(failCount);

        // 如果失败次数超过5次，锁定账户30分钟
        if (failCount >= 5) {
            user.setLockTime(LocalDateTime.now().plusMinutes(30));
        }

        baseMapper.updateById(user);
    }


    /**
     * 分页查询
     * @param userPageQuery
     * @return
     */
    public Page<SysUser> page(UserPageQueryRequest userPageQuery) {
        Page<SysUser> page = userPageQuery.covertToPage();
        return lambdaQuery().eq(StringUtils.isNotEmpty(userPageQuery.getUserNo()), SysUser::getUserNo, userPageQuery.getUserNo())
                .eq(StringUtils.isNotEmpty(userPageQuery.getUserName()), SysUser::getUserName, userPageQuery.getUserName())
                .eq(StringUtils.isNotEmpty(userPageQuery.getEmail()), SysUser::getEmail, userPageQuery.getEmail())
                .eq(StringUtils.isNotEmpty(userPageQuery.getPhone()), SysUser::getPhone, userPageQuery.getPhone())
                .eq(userPageQuery.getGender() != null, SysUser::getGender, userPageQuery.getGender())
                .eq(userPageQuery.getStatus() != null, SysUser::getStatus, userPageQuery.getStatus())
                .page(page);
    }


    /**
     * 根据userNo 查询角色 code 列表 -- 不区分状态
     *
     * @param userNo
     * @return
     */
    public List<String> queryRoleCodeListByUserNo(String userNo) {
        if (StringUtils.isBlank(userNo)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        LambdaQueryWrapper<SysUserRole> userRoleQueryWrapper = new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserNo, userNo);
        List<SysUserRole> sysUserRoles = sysUserRoleMapper.selectList(userRoleQueryWrapper);
        if (CollectionUtils.isEmpty(sysUserRoles)) {
            return new ArrayList<>();
        }
        return sysUserRoles.stream().map(SysUserRole::getRoleCode).collect(Collectors.toList());
    }

    /**
     * 获取多个用户的角色列表
     * @param userNos
     * @param status 角色状态，传入 null 时不限定状态条件
     * @return
     */
    public List<UserRoleDTO> queryRoleListByUserNos(List<String> userNos, Integer status) {
        if (CollectionUtils.isEmpty(userNos)) {
            return Collections.emptyList();
        }
        return sysUserRoleCustomMapper.queryRoleListByUserNos(userNos, status);
    }


    public void deleteByUserNo(String userNo) {
        if (org.apache.commons.lang3.StringUtils.isBlank(userNo)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserNo, userNo));
    }

    public void batchSaveRoles(String userNo, List<String> roleCodes) {
        if (org.apache.commons.lang3.StringUtils.isBlank(userNo)) {
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        if (CollectionUtils.isNotEmpty(roleCodes)) {
            sysUserRoleCustomMapper.batchSave(userNo, roleCodes, StpUtil.getLoginIdAsString());
        }
    }
}