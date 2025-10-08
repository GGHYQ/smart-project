package com.enterprise.scaffold.model.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 菜单信息
 * @date 2025/9/27 02:53:45
 */
@Data
public class MenuAddForm {

    @Schema(description = "菜单编码--唯一")
    @NotBlank(message = "菜单 code 不能为空")
    private String resourceCode;

    @Schema(description = "菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    private String resourceName;

    @Schema(description = "路由名")
    private String routerName;

    @Schema(description = "路由地址")
    private String routerPath;

    @Schema(description = "组件地址")
    private String componentPath;

    @Schema(description = "资源类型（1：菜单，2：按钮，3：API(接口)）")
    private Integer resourceType;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "按钮权限标识")
    private String buttonMark;

    @Schema(description = "接口地址")
    private String apiUri;

    @Schema(description = "父code")
    private String parentCode;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;

    @Schema(description = "元信息")
    private MenuMeta meta;


}
