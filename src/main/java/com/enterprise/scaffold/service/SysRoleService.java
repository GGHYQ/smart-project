package com.enterprise.scaffold.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.manager.SysRoleManager;
import com.enterprise.scaffold.manager.SysRolePermissionManager;
import com.enterprise.scaffold.model.convert.SysRoleConvert;
import com.enterprise.scaffold.model.dto.form.RoleAddForm;
import com.enterprise.scaffold.model.dto.form.RoleEditForm;
import com.enterprise.scaffold.model.dto.form.RolePermissionsUpdateForm;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;
import com.enterprise.scaffold.model.entity.SysRole;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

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
public class SysRoleService {

    private final SysRoleManager sysRoleManager;

    private final SysRolePermissionManager sysRolePermissionManager;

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
        List<SysRole> roleList = sysRoleManager.list();
        return SysRoleConvert.INSTANCE.convertToVoList(roleList);
    }

    public List<RoleOptionVo> optionList() {
        List<SysRole> roleList = sysRoleManager.selectList();
        return SysRoleConvert.INSTANCE.convertToOptionVoList(roleList);
    }

    public List<String> queryRolePermissions(Long roleId, String roleCode) {
        if (roleId != null && roleId != 0) {
            return sysRolePermissionManager.listPermissionByRoleId(roleId);
        } else if (StringUtils.isNotBlank(roleCode)) {
            return sysRolePermissionManager.listPermissionByRoleCode(roleCode);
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

    public Boolean updateRolePermissions(RolePermissionsUpdateForm rolePermissionsUpdateForm) {
        int result = sysRolePermissionManager.updatePermissionByRoleCodes(rolePermissionsUpdateForm.getRoleCode(), rolePermissionsUpdateForm.getPermissions());
        log.debug("[updateRolePermissions] 更新角色{}权限完成 更新后的角色权限有{}条",rolePermissionsUpdateForm.getRoleCode(), result );
        if(CollectionUtils.isEmpty(rolePermissionsUpdateForm.getPermissions())){
            return true;
        }
        return result == rolePermissionsUpdateForm.getPermissions().size();
    }

}