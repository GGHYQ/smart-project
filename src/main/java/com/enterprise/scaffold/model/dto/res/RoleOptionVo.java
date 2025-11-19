package com.enterprise.scaffold.model.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 角色下拉选项实体
 * @date 2025/10/10 16:03:19
 */
@Data
public class RoleOptionVo {

    @Schema(description = "角色code")
    private String roleCode;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色状态")
    private Integer status;
}
