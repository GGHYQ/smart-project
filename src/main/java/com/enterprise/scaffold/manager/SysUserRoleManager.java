package com.enterprise.scaffold.manager;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysUserMapper;
import com.enterprise.scaffold.model.entity.SysRole;
import com.enterprise.scaffold.model.entity.SysUser;
import com.enterprise.scaffold.model.entity.SysUserRole;
import com.enterprise.scaffold.mapper.SysUserRoleMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户角色关联表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserRoleManager extends ServiceImpl<SysUserRoleMapper, SysUserRole>{

    /**
     * 根据userNo 查询角色 code 列表
     * @param userNo
     * @return
     */
    public List<String> queryRoleCodeListByUserNo(String userNo){
        if(StringUtils.isBlank(userNo)){
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        List<SysUserRole> sysUserRoles = lambdaQuery().eq(SysUserRole::getUserNo, userNo).list();
        if(CollectionUtils.isEmpty(sysUserRoles)){
            return new ArrayList<>();
        }
        return sysUserRoles.stream().map(SysUserRole::getRoleCode).toList();
    }

}