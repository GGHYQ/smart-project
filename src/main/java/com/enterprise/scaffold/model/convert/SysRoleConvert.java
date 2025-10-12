package com.enterprise.scaffold.model.convert;

import com.enterprise.scaffold.model.dto.form.RoleAddForm;
import com.enterprise.scaffold.model.dto.form.RoleEditForm;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.dto.res.RoleVo;
import com.enterprise.scaffold.model.entity.SysRole;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 角色类转换器
 * @date 2025/10/10 15:56:33
 */
@Mapper
public interface SysRoleConvert {

    SysRoleConvert INSTANCE = Mappers.getMapper(SysRoleConvert.class);

    RoleVo covertToVo(SysRole sysRole);

    List<RoleVo> convertToVoList(List<SysRole> sysRoleList);

    List<RoleOptionVo> convertToOptionVoList(List<SysRole> sysRoleList);

    SysRole covertAddFormToEntity(RoleAddForm form);

    SysRole covertEditFormToEntity(RoleEditForm form);
}
