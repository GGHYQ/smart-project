package com.enterprise.scaffold.mapper.custom;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.dto.UserRoleDTO;
import com.enterprise.scaffold.model.entity.SysRole;
import com.enterprise.scaffold.model.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户角色关联表 Mapper 接口
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-28
 */
@Mapper
public interface SysUserRoleCustomMapper extends BaseMapper<SysUserRole> {

    /**
     * 批量查询用户角色信息
     *
     * @param userNos
     * @return
     */
    List<UserRoleDTO> queryRoleListByUserNos(@Param("userNos") List<String> userNos, @Param("status") Integer status);

    int batchSave(@Param("userNo") String userNo, @Param("roleCodes") List<String> roleCodes, @Param("createBy") String createBy);

}
