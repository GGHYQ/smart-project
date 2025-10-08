package com.enterprise.scaffold.common.aspect;

import com.enterprise.scaffold.common.annotation.DataSource;
import com.enterprise.scaffold.config.DataSourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 数据源切换切面
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Aspect
@Component
@Order(1) // 确保在事务切面之前执行
public class DataSourceAspect {

    /**
     * 切点：带有@DataSource注解的方法
     */
    @Pointcut("@annotation(com.enterprise.scaffold.common.annotation.DataSource) " +
              "|| @within(com.enterprise.scaffold.common.annotation.DataSource)")
    public void dataSourcePointcut() {}

    /**
     * 环绕通知：切换数据源
     */
    @Around("dataSourcePointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        // 获取目标方法
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        
        // 获取@DataSource注解
        DataSource dataSourceAnnotation = getDataSourceAnnotation(method, point.getTarget().getClass());
        
        if (dataSourceAnnotation != null) {
            String dataSourceType = dataSourceAnnotation.value();
            
            // 设置数据源
            DataSourceConfig.DataSourceContextHolder.setDataSourceType(dataSourceType);
            log.debug("切换到数据源: {} - 方法: {}.{}", 
                    dataSourceType, method.getDeclaringClass().getSimpleName(), method.getName());
        }

        try {
            return point.proceed();
        } finally {
            // 清除数据源设置
            DataSourceConfig.DataSourceContextHolder.clearDataSourceType();
            log.debug("清除数据源设置 - 方法: {}.{}", 
                    method.getDeclaringClass().getSimpleName(), method.getName());
        }
    }

    /**
     * 获取@DataSource注解
     * 优先从方法上获取，如果方法上没有，则从类上获取
     */
    private DataSource getDataSourceAnnotation(Method method, Class<?> targetClass) {
        // 优先从方法上获取注解
        DataSource dataSource = AnnotationUtils.findAnnotation(method, DataSource.class);
        if (dataSource != null) {
            return dataSource;
        }
        
        // 从类上获取注解
        return AnnotationUtils.findAnnotation(targetClass, DataSource.class);
    }
}