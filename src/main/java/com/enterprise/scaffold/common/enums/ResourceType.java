package com.enterprise.scaffold.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author hu
 * @version 1.0
 * @description 资源状态
 * @date 2025/9/27 05:45:21
 */
@Getter
@AllArgsConstructor
public enum ResourceType implements CodeBaseEnum{
    MENU(1, "菜单"),
    BUTTON(2, "按钮"),
    API(3, "接口"),


    UNKNOWN(99, "未知"),
    ;
    private final int code;

    private final String desc;
}
