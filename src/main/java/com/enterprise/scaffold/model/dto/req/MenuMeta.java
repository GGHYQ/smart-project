package com.enterprise.scaffold.model.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author hu
 * @version 1.0
 * @description 菜单元信息
 * @date 2025/10/8 22:16:43
 */
@Data
public class MenuMeta {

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

    @Schema(description = "父级路径")
    private String parentPath;
}
