package com.enterprise.scaffold.model.dto.form;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 新增角色表单信息
 * @date 2025/10/10 15:57:58
 */
@Data
public class RoleAddForm {

    @Schema(description = "角色code")
    @NotBlank(message = "角色code不能为空")
    private String roleCode;

    @Schema(description = "角色名称")
    @NotBlank(message = "角色名称不能为空")
    private String roleName;

    @Schema(description = "角色备注")
    private String remark;

    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;
}
