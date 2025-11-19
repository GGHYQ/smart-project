package com.enterprise.scaffold.service;

import com.enterprise.scaffold.model.dto.res.MenuVo;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 权限服务接口
 * @date 2025/10/19 21:09:49
 */
public interface IPermissionService {

    /**
     * 获取当前用户授权的菜单
     *
     * @return
     */
    List<MenuVo> listMenuByLogin();

    /**
     * 获取当前登录用户可访问的 uri 列表
     * @return
     */
    List<String> currentUserPermissionURIList();
}
