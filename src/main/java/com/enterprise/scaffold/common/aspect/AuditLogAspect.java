package com.enterprise.scaffold.common.aspect;

import cn.dev33.satoken.session.SaSession;
import com.enterprise.scaffold.common.constant.Constant;
import com.enterprise.scaffold.common.message.AuditLog;
import com.enterprise.scaffold.common.message.KafkaMessageProducer;
import com.enterprise.scaffold.security.model.dto.res.LoginResponse;
import com.enterprise.scaffold.utils.IdGenerator;
import cn.dev33.satoken.stp.StpUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 审计日志切面
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final KafkaMessageProducer kafkaMessageProducer;

    /**
     * 切点：需要审计的操作（增删改）
     */
    @Pointcut("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public void auditPointcut() {}

    /**
     * 环绕通知：记录审计日志
     */
    @Around("auditPointcut()")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        
        // 获取用户信息
        String userNo = "anonymous";
        String username = "anonymous";
        try {
            if (StpUtil.isLogin()) {
                userNo = StpUtil.getLoginIdAsString();
                // 从Session或数据库获取用户名
                LoginResponse.UserInfo userInfo = StpUtil.getSession().getModel(SaSession.USER, LoginResponse.UserInfo.class);
                username = userInfo== null ? username : userInfo.getUserName();
            }
        } catch (Exception e) {
            log.debug("获取用户信息失败: {}", e.getMessage());
        }
        
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String action = getActionByMethod(request != null ? request.getMethod() : "UNKNOWN");
        String resource = getResourceName(className, methodName);
        
        Object result = null;
        String operationResult = "SUCCESS";
        String details = "";
        
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            operationResult = "FAILED";
            details = e.getMessage();
            throw e;
        } finally {
            // 发送审计日志到Kafka
            try {
                AuditLog auditLog = new AuditLog();
                auditLog.setLogId(IdGenerator.nextUUID());
                auditLog.setUserNo(userNo);
                auditLog.setUsername(username);
                auditLog.setAction(action);
                auditLog.setResource(resource);
                auditLog.setActionTime(LocalDateTime.now());
                auditLog.setIpAddress(getClientIpAddress(request));
                auditLog.setUserAgent(request != null ? request.getHeader("User-Agent") : "");
                auditLog.setResult(operationResult);
                auditLog.setDetails(details);
                
                kafkaMessageProducer.sendAuditLog(auditLog);
                
                log.info("审计日志 - 用户: {}, 操作: {}, 资源: {}, 结果: {}",
                        username, action, resource, operationResult);
            } catch (Exception e) {
                log.error("发送审计日志失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 根据HTTP方法获取操作类型
     */
    private String getActionByMethod(String httpMethod) {
        switch (httpMethod.toUpperCase()) {
            case "POST":
                return "CREATE";
            case "PUT":
                return "UPDATE";
            case "DELETE":
                return "DELETE";
            case "GET":
                return "READ";
            default:
                return "UNKNOWN";
        }
    }

    /**
     * 获取资源名称
     */
    private String getResourceName(String className, String methodName) {
        // 从Controller类名提取资源名称
        String resource = className.replace("Controller", "");
        return resource + "." + methodName;
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        
        // 对于通过多个代理的情况，第一个IP为客户端真实IP
        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        
        return ipAddress;
    }
}