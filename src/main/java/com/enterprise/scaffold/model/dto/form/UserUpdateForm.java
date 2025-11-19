package com.enterprise.scaffold.model.dto.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

/**
 * 用户更新DTO
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@Schema(description = "用户更新请求")
public class UserUpdateForm {

    @Schema(description = "用户ID", example = "1")
    @NotNull(message = "用户ID不能为空")
    private Long id;

    @Schema(description = "账号")
    @NotBlank(message = "账号不能为空")
    @Size(min = 4, max = 30, message = "账号长度必须在 4-20字符之间")
    private String userNo;

    @Schema(description = "用户名", example = "admin")
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 20, message = "用户名长度必须在2-20之间")
    private String userName;

//    @Schema(description = "密码", example = "123456")
//    @NotBlank(message = "密码不能为空")
//    @Size(min = 6, max = 20, message = "密码长度必须在6-20之间")
//    private String password;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "邮箱", example = "admin@example.com")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Schema(description = "性别（0：未知，1：男，2：女）", example = "1")
    private Integer gender = 0;

    @Schema(description = "状态（0：禁用，1：启用）", example = "1")
    private Integer status = 1;

    @Schema(description = "备注", example = "系统管理员")
    @Size(max = 256, message = "备注长度不能超过256")
    private String remark;


    @Schema(description = "用户拥有的角色 Code")
    private List<String> roleCodes;
}