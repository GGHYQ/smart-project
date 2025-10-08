package com.enterprise.scaffold.manager;

import com.enterprise.scaffold.model.entity.SysConfig;
import com.enterprise.scaffold.mapper.SysConfigMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * <p>
 * 系统配置表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigManager extends ServiceImpl<SysConfigMapper, SysConfig>{


}