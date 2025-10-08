package com.enterprise.scaffold.common.annotation;

import java.lang.annotation.*;

/**
 * @author hu
 * @version 1.0
 * @description 属性脱敏
 * @date 2025/9/13 14:32:12
 */
// 1. 自定义脱敏注解
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Sensitive {
    SensitiveType value();
    enum SensitiveType {
        MOBILE, // 手机号
        EMAIL,  // 邮箱
        ID_CARD // 身份证
        // 可扩展更多类型
    }
}
