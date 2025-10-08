package com.enterprise.scaffold.common.annotation;

import java.lang.annotation.*;

/**
 * 数据源注解
 * 用于指定方法使用的数据源类型
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataSource {

    /**
     * 数据源类型
     * master: 主数据源（写）
     * slave: 从数据源（读）
     */
    String value() default "master";
}