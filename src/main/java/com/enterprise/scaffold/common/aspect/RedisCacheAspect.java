package com.enterprise.scaffold.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

/**
 * Redis缓存性能监控切面
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Aspect
@Component
public class RedisCacheAspect {

    /**
     * 监控所有缓存操作的性能
     */
    @Around("@annotation(cacheable)")
    public Object around(ProceedingJoinPoint joinPoint, Cacheable cacheable) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String cacheNames = String.join(",", cacheable.value());
        
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            if (executionTime > 1000) { // 超过1秒记录警告
                log.warn("缓存操作耗时较长 - {}#{} - 缓存: {} - 耗时: {}ms", 
                        className, methodName, cacheNames, executionTime);
            } else {
                log.debug("缓存操作完成 - {}#{} - 缓存: {} - 耗时: {}ms", 
                        className, methodName, cacheNames, executionTime);
            }
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("缓存操作异常 - {}#{} - 缓存: {} - 耗时: {}ms - 错误: {}", 
                    className, methodName, cacheNames, executionTime, e.getMessage(), e);
            throw e;
        }
    }
}