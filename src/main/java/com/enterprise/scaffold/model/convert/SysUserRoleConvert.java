package com.enterprise.scaffold.model.convert;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author hu
 * @version 1.0
 * @description 用户信息实体转换
 * @date 2025/9/22 17:53:46
 */
@Mapper
public interface SysUserRoleConvert {

    SysUserRoleConvert INSTANCE = Mappers.getMapper(SysUserRoleConvert.class);


}
