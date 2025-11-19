package com.enterprise.scaffold.security.model.dto;

import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 登录用户信息
 * @date 2025/10/20 22:46:36
 */
@Data
public class LoginUserInfo {

    private Long id;

    private String userNo;

    private String userName;

    private String email;

    private String avatar;

    private String phone;

    private Integer gender;

    private boolean superAdmin;
}
