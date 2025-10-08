package com.enterprise.scaffold.model.dto;

import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 用户角色资源实体
 * @date 2025/9/24 09:45:27
 */
@Data
public class UserResourceDTO {


    private String userNo;

    /**
     * 权限编码
     */
    private String resourceCode;

    /**
     * 权限名称
     */
    private String resourceName;

    /**
     * 资源类型（1：菜单，2：按钮，3：API(接口)）
     */
    private Integer resourceType;

    /**
     * 资源值
     */
    private String resourceValue;

    /**
     * 路由
     */
    private String routerName;

    /**
     * 接口地址
     */
    private String apiUri;

    /**
     * 父code
     */
    private String parentCode;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 资源状态（0：禁用，1：启用）
     */
    private Integer resourceStatus;

}
