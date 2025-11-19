package com.enterprise.scaffold.model.convert;

import com.enterprise.scaffold.model.dto.SysUserDTO;
import com.enterprise.scaffold.model.dto.form.UserCreateForm;
import com.enterprise.scaffold.model.dto.form.UserUpdateForm;
import com.enterprise.scaffold.model.dto.res.UserVO;
import com.enterprise.scaffold.model.entity.SysUser;
import com.enterprise.scaffold.security.model.dto.LoginUserInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * @author hu
 * @version 1.0
 * @description 用户信息实体转换
 * @date 2025/9/22 17:53:46
 */
@Mapper
public interface SysUserConvert {

    SysUserConvert INSTANCE = Mappers.getMapper(SysUserConvert.class);

    SysUserDTO entity2DTO(SysUser user);

    UserVO dto2VO(SysUserDTO user);

    UserVO entity2VO(SysUser user);

    @Mapping(target = "password" , source = "tempPassword")
    SysUser userCreateForm2Entity(UserCreateForm userCreateForm);

    SysUser userUpdateForm2Entity(UserUpdateForm userUpdateForm);

    @Mapping(target = "superAdmin" , expression = "java(sysUser.getSuperAdminFlag() != null && sysUser.getSuperAdminFlag() == 1)")
    LoginUserInfo entity2LoginUserInfo(SysUser sysUser);
}
