package com.enterprise.scaffold.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.enterprise.scaffold.common.enums.ResourceType;
import com.enterprise.scaffold.manager.PermissionManager;
import com.enterprise.scaffold.model.dto.res.MenuVo;
import com.enterprise.scaffold.model.entity.SysResource;
import com.enterprise.scaffold.service.IPermissionService;
import com.enterprise.scaffold.utils.JacksonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author hu
 * @version 1.0
 * @description 权限相关服务
 * @date 2025/10/17 21:27:46
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements IPermissionService {

    private final PermissionManager permissionManager;


    /**
     * 查询当前登录用户拥有的菜单
     *
     * @return
     */
    public List<MenuVo> listMenuByLogin() {
        String loginUserNo = StpUtil.getLoginIdAsString();
        // 获取用户所有的资源 code
        List<SysResource> resourceList = permissionManager.queryResourceListByUserNo(loginUserNo);
        return covertResourceList2MenuVo(resourceList);
    }


    // 获取用户拥有的权限(资源)
    public List<String> currentUserPermissionURIList() {
        String loginUserNo = StpUtil.getLoginIdAsString();
        // 获取用户拥有的全部有效权限
        List<SysResource> resourceList = permissionManager.queryResourceListByUserNo(loginUserNo);
        if(CollectionUtils.isEmpty(resourceList)){
            return new ArrayList<>();
        }
        return resourceList.stream().map(SysResource::getApiUri).filter(StringUtils::isNotBlank).toList();
    }


    /**
     * 将资源 list 转换为菜单 list
     *
     * @param resourceList
     * @return
     */
    private List<MenuVo> covertResourceList2MenuVo(List<SysResource> resourceList) {
        if (CollectionUtils.isEmpty(resourceList)) {
            return new ArrayList<>();
        }
        final String rootParentCode = "";
        final Map<String, List<SysResource>> resourceGroup = resourceList.stream()
                .filter(item -> ResourceType.MENU.match(item.getResourceType()) || ResourceType.BUTTON.match(item.getResourceType()))
                .collect(Collectors.groupingBy(item -> StringUtils.trim(item.getParentCode())));

        return resourceGroup.get(rootParentCode).stream()
                .map(item -> convertResource2MenuVo(item, resourceGroup))
                .collect(Collectors.toList());
    }

    /**
     * 系统资源信息 转为 菜单信息
     *
     * @param resource
     * @param resourceGroup
     * @return
     */
    private MenuVo convertResource2MenuVo(SysResource resource, Map<String, List<SysResource>> resourceGroup) {
        MenuVo menuVo = new MenuVo();
        menuVo.setCode(resource.getResourceCode());
        menuVo.setName(resource.getResourceCode());
        menuVo.setPath(resource.getRouterPath());
        menuVo.setComponent(resource.getComponentPath());
        // 校验是否为 json 字符串
        final MenuVo.Meta meta;
        if (JacksonUtils.isValidJson(resource.getMetaInfo())) {
            meta = JacksonUtils.fromJson(resource.getMetaInfo(), MenuVo.Meta.class);
        } else {
            meta = new MenuVo.Meta();
        }
        if (StringUtils.isNotBlank(resource.getResourceName())) {
            meta.setTitle(resource.getResourceName());
        }
        if (StringUtils.isNotBlank(resource.getIcon())) {
            meta.setIcon(resource.getIcon());
        }
        meta.setFirstLevel(StringUtils.isBlank(resource.getParentCode()));
        if (ResourceType.BUTTON.match(resource.getResourceType())) {
            meta.setAuthButton(true);
            meta.setAuthMark(resource.getButtonMark());
        }
        meta.setUpdateTime(resource.getUpdateTime());
        menuVo.setMeta(meta);

        if (MapUtils.isEmpty(resourceGroup)) {
            return menuVo;
        }
        // 获取子节点
        List<SysResource> childrenResources = resourceGroup.get(StringUtils.trim(resource.getResourceCode()));
        if (CollectionUtils.isEmpty(childrenResources)) {
            return menuVo;
        }
        meta.setAuthList(new ArrayList<>(childrenResources.size()));
        menuVo.setChildren(new ArrayList<>(childrenResources.size()));
        childrenResources.forEach(item -> {
            if (ResourceType.BUTTON.match(item.getResourceType())) {
                MenuVo.AuthInfo authInfo = new MenuVo.AuthInfo();
                authInfo.setAuthMark(item.getButtonMark());
                authInfo.setTitle(item.getResourceName());
                meta.getAuthList().add(authInfo);
            } else if (ResourceType.MENU.match(item.getResourceType())) {
                menuVo.getChildren().add(convertResource2MenuVo(item, resourceGroup));
            }
        });
        return menuVo;
    }

}
