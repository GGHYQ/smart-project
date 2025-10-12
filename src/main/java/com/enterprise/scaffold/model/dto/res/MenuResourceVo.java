package com.enterprise.scaffold.model.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 资源配置
 * @date 2025/9/29 07:40:18
 */
@Data
public class MenuResourceVo {
    @Schema(description = "资源 id")
    private Long id;

    @Schema(description = "菜单编码--唯一")
    private String resourceCode;

    @Schema(description = "菜单名称")
    private String resourceName;

    @Schema(description = "路由名")
    private String routerName;

    @Schema(description = "路由地址")
    private String routerPath;

    @Schema(description = "父路由地址(前端辅助展示)")
    private String  parentRouterPath;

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
    private Meta meta;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "子菜单")
    private List<MenuResourceVo> children;

    @Data
    public static class Meta {

        @Schema(description = "是否显示徽章")
        private boolean showBadge;

        @Schema(description = "文本徽章")
        private String showTextBadge;

        @Schema(description = "是否在菜单中隐藏")
        private boolean isHide;

        @Schema(description = "是否在标签页中隐藏")
        private boolean isHideTab;

        @Schema(description = "外部链接")
        private String link;

        @Schema(description = "是否为iframe")
        private boolean isIframe;

        @Schema(description = "是否缓存")
        private boolean keepAlive;

        @Schema(description = "是否固定标签页")
        private boolean fixedTab;

        @Schema(description = "激活菜单路径")
        private String activePath;

        @Schema(description = "是否为全屏页面")
        private boolean isFullPage;
//
//        @Schema(description = "父级路径")
//        private String parentPath;
    }

}
