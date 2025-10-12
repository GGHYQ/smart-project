package com.enterprise.scaffold.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author hu
 * @version 1.0
 * @description 用户状态枚举
 * @date 2025/9/17 05:40:23
 */
@Getter
@AllArgsConstructor
public enum RoleStatus implements CodeBaseEnum {
    PENDING(0, "待生效"),
    ENABLE(1, "有效"),
    DISABLE(2, "禁用"),

    ;
    private final int code;

    private final String desc;

}
