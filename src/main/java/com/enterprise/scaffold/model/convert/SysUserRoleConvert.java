package com.enterprise.scaffold.model.convert;

import com.enterprise.scaffold.model.dto.UserRoleDTO;
import com.enterprise.scaffold.model.dto.res.RoleOptionVo;
import com.enterprise.scaffold.model.entity.SysUserRole;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 用户信息实体转换
 * @date 2025/9/22 17:53:46
 */
@Mapper
public interface SysUserRoleConvert {

    SysUserRoleConvert INSTANCE = Mappers.getMapper(SysUserRoleConvert.class);

    List<RoleOptionVo> userRoleDTO2RoleOptionVo(List<UserRoleDTO> userRoleDTOs);
}
