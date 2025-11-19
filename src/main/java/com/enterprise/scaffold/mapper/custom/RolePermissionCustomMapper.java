package com.enterprise.scaffold.mapper.custom;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.entity.SysResource;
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

    /**
     * 查询用户拥有的资源code，不限制资源状态
     * @param userNo
     * @param roleStatus 角色状态 传 null 表示不限制角色状态
     * @return
     */
    List<String> listResourceCodesByUserNo(@Param("userNo") String userNo, @Param("roleStatus") Integer roleStatus);


    List<String> listResourceCodesByRoleId(@Param("roleId") Long roleId);

    /**
     * 批量新增
     *
     * @param roleCode
     * @param resourcresourceList
     * @return
     */
    int batchInsertRolePermission(@Param("roleCode") String roleCode, @Param("resourceCodeList") List<String> resourcresourceList, @Param("createBy") String createBy);
}
