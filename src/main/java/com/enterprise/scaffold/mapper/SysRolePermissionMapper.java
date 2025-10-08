package com.enterprise.scaffold.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.entity.SysRolePermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 角色权限关联表 Mapper 接口
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-28
 */
@Mapper
public interface SysRolePermissionMapper extends BaseMapper<SysRolePermission> {

}
