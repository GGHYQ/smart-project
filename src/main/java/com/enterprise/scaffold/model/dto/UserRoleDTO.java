package com.enterprise.scaffold.model.dto;

import lombok.Data;

/**
 * @description 用户角色数据
 * @author hu
 * @date 2025/10/14 23:49:08
 * @version 1.0
 */
@Data
public class UserRoleDTO {

     private String userNo;

     private String roleCode;

     private String roleName;

     private Integer roleStatus;
}
