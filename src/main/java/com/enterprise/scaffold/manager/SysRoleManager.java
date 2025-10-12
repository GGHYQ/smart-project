package com.enterprise.scaffold.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.mapper.SysUserMapper;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;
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
public class SysRoleManager extends ServiceImpl<SysRoleMapper, SysRole> {


    public IPage<SysRole> page(RoleQueryVo roleQueryVo) {
        Page<SysRole> page = roleQueryVo.covertToPage();
        return lambdaQuery()
                .eq(StringUtils.isNotEmpty(roleQueryVo.getRoleCode()), SysRole::getRoleCode, roleQueryVo.getRoleCode())
                .eq(StringUtils.isNotEmpty(roleQueryVo.getRoleName()), SysRole::getRoleName, roleQueryVo.getRoleName())
                .page(page);
    }


    public List<SysRole> selectList() {
        return list();
    }

    public boolean createRole(SysRole sysRole) {
        sysRole.setId(null);
        return save(sysRole);
    }

    public boolean updateRole(SysRole sysRole) {
        if(sysRole == null || sysRole.getId() == null || sysRole.getId() == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        return updateById(sysRole);
    }

}