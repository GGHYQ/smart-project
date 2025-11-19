package com.enterprise.scaffold.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.common.exception.BusinessException;
import com.enterprise.scaffold.common.result.ResultCode;
import com.enterprise.scaffold.manager.SysRoleManager;
import com.enterprise.scaffold.model.convert.SysRoleConvert;
import com.enterprise.scaffold.model.dto.form.RoleAddForm;
import com.enterprise.scaffold.model.dto.form.RoleEditForm;
import com.enterprise.scaffold.model.dto.form.RolePermissionsUpdateForm;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;
import com.enterprise.scaffold.model.entity.SysRole;
import com.enterprise.scaffold.service.ISysRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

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
public class SysRoleServiceImpl implements ISysRoleService {

    private final SysRoleManager sysRoleManager;
    /**
     * 分页查询角色列表
     *
     * @param roleQueryVo
     * @return
     */
    public IPage<RoleVo> page(RoleQueryVo roleQueryVo) {
        IPage<SysRole> roleIPage = sysRoleManager.page(roleQueryVo);
        return roleIPage.convert(SysRoleConvert.INSTANCE::covertToVo);
    }

    public List<RoleVo> list() {
        List<SysRole> roleList = sysRoleManager.allRoles();
        return SysRoleConvert.INSTANCE.convertToVoList(roleList);
    }

    @Override
    public RoleVo getById(Long id) {
        if(id == null){
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        return SysRoleConvert.INSTANCE.covertToVo(sysRoleManager.getById(id));
    }

    @Override
    public RoleVo getByRoleCode(String roleCode) {
        if(StringUtils.isBlank(roleCode)){
            throw new BusinessException(ResultCode.PARAM_MISSING);
        }
        return SysRoleConvert.INSTANCE.covertToVo(sysRoleManager.getByRoleCode(roleCode));
    }

    public List<RoleOptionVo> optionList() {
        List<SysRole> roleList = sysRoleManager.allRoles();
        return SysRoleConvert.INSTANCE.convertToOptionVoList(roleList);
    }

    public List<String> queryRolePermissions(Long roleId, String roleCode) {
        if (roleId != null && roleId != 0) {
            return sysRoleManager.listPermissionByRoleId(roleId);
        } else if (StringUtils.isNotBlank(roleCode)) {
            return sysRoleManager.listPermissionByRoleCode(roleCode);
        }
        return new ArrayList<>();
    }

    public Boolean addRole(RoleAddForm roleAddForm) {
        SysRole sysRole = SysRoleConvert.INSTANCE.covertAddFormToEntity(roleAddForm);
        return sysRoleManager.createRole(sysRole);
    }

    public Boolean editRole(RoleEditForm roleEditForm) {
        SysRole sysRole = SysRoleConvert.INSTANCE.covertEditFormToEntity(roleEditForm);
        return sysRoleManager.updateRole(sysRole);
    }

    /**
     * 更新角色权限
     * @param rolePermissionsUpdateForm
     * @return
     */
    public Boolean updateRolePermissions(RolePermissionsUpdateForm rolePermissionsUpdateForm) {
        int result = sysRoleManager.updatePermissionsByRoleCode(rolePermissionsUpdateForm.getRoleCode(), rolePermissionsUpdateForm.getPermissions());
        log.debug("[updateRolePermissions] 更新角色{}权限完成 更新后的角色权限有{}条",rolePermissionsUpdateForm.getRoleCode(), result );
        if(CollectionUtils.isEmpty(rolePermissionsUpdateForm.getPermissions())){
            return true;
        }
        return result == rolePermissionsUpdateForm.getPermissions().size();
    }

}