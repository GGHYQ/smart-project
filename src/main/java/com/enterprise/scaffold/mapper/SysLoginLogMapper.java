package com.enterprise.scaffold.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.enterprise.scaffold.model.entity.SysLoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 登录日志表 Mapper 接口
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-28
 */
@Mapper
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

}
