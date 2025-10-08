package com.enterprise.scaffold.model.dto.res;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author hu
 * @version 1.0
 * @description 菜单信息
 * @date 2025/9/27 02:53:45
 */
@Data
public class MenuVo {

    @Schema(description = "菜单编码--唯一")
    private String code;

    @Schema(description = "路由名")
    private String name;

    @Schema(description = "路由地址")
    private String path;

    @Schema(description = "组件地址")
    private String component;

    @Schema(description = "元信息")
    private Meta meta;

    @Schema(description = "子菜单")
    private List<MenuVo> children;

    @Data
    public static class Meta{

        @Schema(description = "路由标题")
        private String title;

        @Schema(description = "路由图标")
        private String icon;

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

        @Schema(description = "操作权限")
        private List<AuthInfo> authList;

        @Schema(description = "是否为一级菜单")
        private boolean isFirstLevel;

//        @Schema(description = "角色权限")
//        private String roles;

        @Schema(description = "是否固定标签页")
        private boolean fixedTab;

        @Schema(description = "激活菜单路径")
        private String activePath;

        @Schema(description = "是否为全屏页面")
        private boolean isFullPage;

        @Schema(description = "是否为权限按钮行")
        private boolean isAuthButton;

        @Schema(description = "权限标识")
        private String authMark;

        @Schema(description = "父级路径")
        private String parentPath;

        @Schema(description = "更新时间")
        private LocalDateTime updateTime;
    }

    @Data
    public static class AuthInfo{
        @Schema(description = "按钮组件名称")
        private String title;

        @Schema(description = "组件权限标识")
        private String authMark;
    }
}
