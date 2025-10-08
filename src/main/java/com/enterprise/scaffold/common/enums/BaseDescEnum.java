package com.enterprise.scaffold.common.enums;

/**
 * @author hu
 * @version 1.0
 * @description 枚举基础类
 * @date 2025/9/17 05:44:43
 */
public interface BaseDescEnum {

    default String getName(){
        return name();
    }

    String name();

    String getDesc();


}
