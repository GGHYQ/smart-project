package com.enterprise.scaffold.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 用户角色关联表 Mapper 接口
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-28
 */
@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

}
