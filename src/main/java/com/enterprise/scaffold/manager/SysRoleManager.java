package com.enterprise.scaffold.manager;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysUserMapper;
import com.enterprise.scaffold.model.entity.SysRole;
import com.enterprise.scaffold.mapper.SysRoleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.enterprise.scaffold.model.entity.SysUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleManager extends ServiceImpl<SysRoleMapper, SysRole>{

    private final SysRoleMapper sysRoleMapper;

}