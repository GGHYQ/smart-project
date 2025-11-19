package com.enterprise.scaffold.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.enterprise.scaffold.model.dto.form.RoleAddForm;
import com.enterprise.scaffold.model.dto.form.RoleEditForm;
import com.enterprise.scaffold.model.dto.form.RolePermissionsUpdateForm;
import com.enterprise.scaffold.model.dto.req.RoleQueryVo;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 角色接口
 * @date 2025/10/19 21:08:39
 */
public interface ISysRoleService {

    IPage<RoleVo> page(RoleQueryVo roleQueryVo);

    List<RoleVo> list();

    RoleVo getById(Long id);

    RoleVo getByRoleCode(String roleCode);

    List<RoleOptionVo> optionList();

    List<String> queryRolePermissions(Long roleId, String roleCode);

    Boolean addRole(RoleAddForm roleAddForm);

    Boolean editRole(RoleEditForm roleEditForm);

    Boolean updateRolePermissions(RolePermissionsUpdateForm rolePermissionsUpdateForm);
}
