package com.enterprise.scaffold.common.enums;

/**
 * @author hu
 * @version 1.0
 * @description 包含 code 属性的基础枚举
 * @date 2025/9/17 07:02:26
 */
public interface CodeBaseEnum extends BaseDescEnum {
    int getCode();

    /**
     * code 相等
     * @param code
     * @return
     */
    default boolean match(Integer code){
        return code != null && code == getCode();
    }

    /**
     * code 不相等
     * @param code
     * @return
     */
    default boolean noMatch(Integer code){
        return !match(code);
    }
}
