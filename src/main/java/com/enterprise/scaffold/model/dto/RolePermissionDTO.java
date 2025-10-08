package com.enterprise.scaffold.model.dto;

import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 角色权限
 * @date 2025/9/22 21:14:22
 */
@Data
public class RolePermissionDTO {

    /**
     * 角色code
     */
    private String roleCode;

    /**
     * 权限编码
     */
    private String resourceCode;
}
