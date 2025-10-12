package com.enterprise.scaffold.model.dto.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 角色编辑表单
 * @date 2025/10/10 16:01:30
 */
@Data
public class RolePermissionsUpdateForm {

    @Schema(description = "角色code")
    @NotBlank(message = "角色code不能为空")
    private String roleCode;

    @Schema(description = "权限列表")
    private List<String> permissions;

}
