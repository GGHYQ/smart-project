package com.enterprise.scaffold.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author hu
 * @version 1.0
 * @description 性别枚举
 * @date 2025/9/17 07:42:57
 */
@Getter
@AllArgsConstructor
public enum GenderEnum implements CodeBaseEnum{
    UNKNOWN(0, "未知"),
    MALE(1, "男"),
    FEMALE(2, "女"),
    ;
    private final int code;

    private final String desc;
}
