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
public enum ResourceStatus implements CodeBaseEnum{
    INVALID(0, "无效"),
    VALID(1, "有效"),

    ;
    private final int code;

    private final String desc;
}
