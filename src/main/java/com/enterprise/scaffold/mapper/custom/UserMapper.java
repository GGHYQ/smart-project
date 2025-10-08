package com.enterprise.scaffold.mapper.custom;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 用户Mapper接口
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
    
    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户
     * 
     * @param email 邮箱
     * @return 用户信息
     */
    SysUser selectByEmail(@Param("email") String email);

    /**
     * 根据手机号查询用户
     * 
     * @param phone 手机号
     * @return 用户信息
     */
    SysUser selectByPhone(@Param("phone") String phone);
    
    /**
     * 逻辑删除用户
     * @param id 用户ID
     * @return 影响行数
     */
    @Update("UPDATE sys_user SET deleted = 1 WHERE id = #{id}")
    int logicDeleteById(@Param("id") Long id);

    /**
     * 逻辑删除用户
     * @param userId 用户ID
     * @return 影响行数
     */
    @Update("UPDATE sys_user SET deleted = 1 WHERE user_id = #{userId}")
    int logicDeleteByUserId(@Param("userId") Long userId);

}