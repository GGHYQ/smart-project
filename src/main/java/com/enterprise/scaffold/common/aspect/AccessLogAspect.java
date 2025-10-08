package com.enterprise.scaffold.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * 接口访问日志切面
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Aspect
@Component
public class AccessLogAspect {

    /**
     * 切点：Controller层的所有方法
     */
    @Pointcut("execution(public * com.enterprise.scaffold.controller..*.*(..))")
    public void accessLog() {}

    /**
     * 环绕通知：记录接口访问日志
     */
    @Around("accessLog()")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        
        if (request != null) {
            log.info("==> 请求开始 - {}:{} - {} {} - 参数: {}",
                    className, methodName,
                    request.getMethod(), request.getRequestURI(),
                    Arrays.toString(args));
        }
        
        Object result = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            log.error("==> 请求异常 - {}:{} - 错误: {}", className, methodName, e.getMessage(), e);
            throw e;
        } finally {
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            if (request != null) {
                log.info("<== 请求结束 - {}:{} - {} {} - 耗时: {}ms",
                        className, methodName,
                        request.getMethod(), request.getRequestURI(),
                        duration);
            }
        }
    }
}