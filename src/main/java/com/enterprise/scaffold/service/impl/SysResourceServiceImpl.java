package com.enterprise.scaffold.service.impl;

import com.enterprise.scaffold.manager.SysResourceManager;
import com.enterprise.scaffold.manager.SysUserManager;
import com.enterprise.scaffold.model.convert.SysResourceConvert;
import com.enterprise.scaffold.model.dto.form.MenuAddForm;
import com.enterprise.scaffold.model.dto.form.MenuEditForm;
import com.enterprise.scaffold.model.dto.res.MenuResourceVo;
import com.enterprise.scaffold.model.entity.SysResource;
import com.enterprise.scaffold.service.ISysResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 权限表 服务类
 * </p>
 *
 * @author xiaoFu
 * @since 2025-09-22
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysResourceServiceImpl implements ISysResourceService {


    private final SysResourceManager sysResourceManager;

    private final SysUserManager sysUserManager;


    /**
     * 查找完整菜单配置
     *
     * @return
     */
    public List<MenuResourceVo> listMenuResourceAll() {
        List<SysResource> resourceList = sysResourceManager.listAllResource();
        return covertResource2MenuResourceVoList(resourceList);
    }

    /**
     * 添加资源
     *
     * @param menuAddForm
     * @return
     */
    public boolean addResource(MenuAddForm menuAddForm) {
        SysResource sysResource = SysResourceConvert.INSTANCE.addForm2Entity(menuAddForm);
        return sysResourceManager.addResource(sysResource);
    }


    /**
     * 编辑资源信息
     *
     * @param menuEditForm
     * @return
     */
    public boolean editResource(MenuEditForm menuEditForm) {
        SysResource sysResource = SysResourceConvert.INSTANCE.editForm2Entity(menuEditForm);
        return sysResourceManager.updateResource(sysResource);
    }


    /**
     * 删除资源
     *
     * @param id
     * @return
     */
    public boolean delResource(Long id) {
        return sysResourceManager.logicDeleteResource(id);
    }


    /**
     * 系统资源信息列表 转为 菜单资源信息列表
     *
     * @param resourceList
     * @return
     */
    private List<MenuResourceVo> covertResource2MenuResourceVoList(List<SysResource> resourceList) {
        if (CollectionUtils.isEmpty(resourceList)) {
            return new ArrayList<>();
        }
        final String rootParentCode = "";
        final Map<String, List<SysResource>> resourceGroup = resourceList.stream()
                .collect(Collectors.groupingBy(item -> StringUtils.trim(item.getParentCode())));
        return resourceGroup.get(rootParentCode).stream()
                .map(item -> convertResource2MenuResourceVo(item, resourceGroup, ""))
                .collect(Collectors.toList());
    }


    /**
     * 系统资源信息 转为 菜单资源信息
     *
     * @param resource
     * @param resourceGroup
     * @return
     */
    private MenuResourceVo convertResource2MenuResourceVo(SysResource resource, Map<String, List<SysResource>> resourceGroup, String parentRouterPath) {
        MenuResourceVo menuResourceVo = SysResourceConvert.INSTANCE.entity2MenuResourceVo(resource);
        if (StringUtils.isNotBlank(menuResourceVo.getRouterPath())) {
            menuResourceVo.setParentRouterPath(StringUtils.trimToEmpty(parentRouterPath));
        }
        // 获取子节点
        List<SysResource> childrenResources = resourceGroup.get(StringUtils.trim(resource.getResourceCode()));
        if (CollectionUtils.isEmpty(childrenResources)) {
            return menuResourceVo;
        }
        menuResourceVo.setChildren(new ArrayList<>(childrenResources.size()));
        String finalParentRouterPath = menuResourceVo.getParentRouterPath() + menuResourceVo.getRouterPath();
        childrenResources.forEach(item -> {
            MenuResourceVo menuResourceVoChildren = convertResource2MenuResourceVo(item, resourceGroup, finalParentRouterPath);
            menuResourceVo.getChildren().add(menuResourceVoChildren);
        });
        return menuResourceVo;
    }


}