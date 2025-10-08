package com.enterprise.scaffold.service;

import cn.dev33.satoken.stp.StpUtil;
import com.enterprise.scaffold.common.enums.ResourceType;
import com.enterprise.scaffold.manager.SysResourceManager;
import com.enterprise.scaffold.manager.SysUserManager;
import com.enterprise.scaffold.model.convert.SysResourceConvert;
import com.enterprise.scaffold.model.dto.req.MenuAddForm;
import com.enterprise.scaffold.model.dto.req.MenuEditForm;
import com.enterprise.scaffold.model.dto.res.MenuResourceVo;
import com.enterprise.scaffold.model.dto.res.MenuVo;
import com.enterprise.scaffold.model.entity.SysResource;
import com.enterprise.scaffold.utils.JacksonUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author hu
 * @version 1.0
 * @description 菜单服务
 * @date 2025/9/27 07:25:59
 */
@Service
@RequiredArgsConstructor
public class MenuService {

    private final SysResourceManager sysResourceManager;

    private final SysUserManager sysUserManager;


    /**
     * 查询当前登录用户拥有的菜单
     *
     * @return
     */
    public List<MenuVo> listMenuByLogin() {
        String loginUserNo = StpUtil.getLoginIdAsString();
        // 获取用户所有的资源 code
        List<String> resourceCodeList = sysUserManager.listUserRoleResourceByUserNo(loginUserNo);
        if (CollectionUtils.isEmpty(resourceCodeList)) {
            return new ArrayList<>();
        }
        List<SysResource> resourceList = sysResourceManager.listByResourceCodes(resourceCodeList);
        return covertResourceList2MenuVo(resourceList);
    }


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
     * @param menuAddForm
     * @return
     */
    public boolean addResource(MenuAddForm menuAddForm) {
        SysResource sysResource = SysResourceConvert.INSTANCE.addForm2Entity(menuAddForm);
        return sysResourceManager.addResource(sysResource);
    }


    /**
     * 编辑资源信息
     * @param menuEditForm
     * @return
     */
    public boolean editResource(MenuEditForm menuEditForm) {
        SysResource sysResource = SysResourceConvert.INSTANCE.editForm2Entity(menuEditForm);
        return sysResourceManager.updateResource(sysResource);
    }


    /**
     * 删除资源
     * @param id
     * @return
     */
    public boolean delResource(Long id) {
        return sysResourceManager.logicDeleteResource(id);
    }





    /**
     * 系统资源信息列表 转为 菜单资源信息列表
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
        return resourceGroup.get(rootParentCode).stream().map(item -> convertResource2MenuResourceVo(item, resourceGroup, "")).toList();
    }


    /**
     * 系统资源信息 转为 菜单资源信息
     * @param resource
     * @param resourceGroup
     * @return
     */
    private MenuResourceVo convertResource2MenuResourceVo(SysResource resource, Map<String, List<SysResource>> resourceGroup, String parentRouterPath) {
        MenuResourceVo menuResourceVo = SysResourceConvert.INSTANCE.entity2MenuResourceVo(resource);
        if(StringUtils.isNotBlank(menuResourceVo.getRouterPath())){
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

        return resourceGroup.get(rootParentCode).stream().map(item -> convertResource2MenuVo(item, resourceGroup)).toList();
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

        if (CollectionUtils.isEmpty(resourceGroup)) {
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
