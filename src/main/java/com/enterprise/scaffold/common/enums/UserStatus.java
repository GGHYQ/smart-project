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
public enum UserStatus implements CodeBaseEnum{
    INVALID(0, "无效"),
    VALID(1, "有效"),

    ;
    private final int code;

    private final String desc;

}
