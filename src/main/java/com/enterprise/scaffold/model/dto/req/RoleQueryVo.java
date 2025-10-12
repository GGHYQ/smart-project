package com.enterprise.scaffold.model.dto.req;

import com.enterprise.scaffold.common.page.PageRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 角色查询 vo
 * @date 2025/10/10 15:35:33
 */
@Data
public class RoleQueryVo extends PageRequest {

    @Schema(description = "角色编号")
    private String roleCode;

    @Schema(description = "角色名称")
    private String roleName;

}
