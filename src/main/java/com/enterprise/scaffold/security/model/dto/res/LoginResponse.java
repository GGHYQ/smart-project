package com.enterprise.scaffold.security.model.dto.res;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 登录响应DTO
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录响应")
public class LoginResponse {

    @Schema(description = "访问令牌")
    private String accessToken;

    @Schema(description = "刷新令牌")
    private String refreshToken;

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "过期时间（秒）")
    private Long expiresIn;

    @Schema(description = "用户信息")
    private UserInfo userInfo;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "用户信息")
    public static class UserInfo {
        
        @Schema(description = "用户ID")
        private Long id;

        @Schema(description = "账号")
        private String userNo;

        @Schema(description = "用户名")
        private String userName;

        @Schema(description = "邮箱")
        private String email;

        @Schema(description = "头像")
        private String avatar;

        @Schema(description = "手机号")
        private String phone;

        @Schema(description = "性别")
        private Integer gender;
//        @Schema(description = "权限列表")
//        private List<String> permissions;
//
//        @Schema(description = "角色列表")
//        private List<String> roles;


    }


}