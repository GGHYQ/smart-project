package com.enterprise.scaffold.mapper.custom;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.entity.SysRolePermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 角色权限关联表 Mapper 接口
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Mapper
public interface RolePermissionCustomMapper extends BaseMapper<SysRolePermission> {

    List<String> listResourceCodeByUserNo(@Param("userNo") String userNo, @Param("resourceStatus") Integer resourceStatus);

    /**
     * 批量新增
     * @param roleCode
     * @param resourcresourceList
     * @return
     */
    int batchInsertRolePermission(@Param("roleCode") String roleCode, @Param("resourceCodeList") List<String> resourcresourceList);
}
