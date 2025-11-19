package com.enterprise.scaffold.model.dto.form;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 角色编辑表单
 * @date 2025/10/10 16:01:30
 */
@Data
public class RoleEditForm {

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Long id;

    @Schema(description = "角色名称")
    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    @Schema(description = "角色备注")
    private String remark;

    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;

}
