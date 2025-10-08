package com.enterprise.scaffold.common.message;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 审计日志
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    /**
     * 日志ID
     */
    @NotBlank(message = "日志ID不能为空")
    private String logId;

    /**
     * 用户ID
     */
    @NotNull(message = "用户账号不能为空")
    private String userNo;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 操作动作
     */
    @NotBlank(message = "操作动作不能为空")
    private String action;

    /**
     * 操作资源
     */
    @NotBlank(message = "操作资源不能为空")
    private String resource;

    /**
     * 操作时间
     */
    @NotNull(message = "操作时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime actionTime;

    /**
     * IP地址
     */
    @NotBlank(message = "IP地址不能为空")
    private String ipAddress;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 操作结果
     */
    @NotBlank(message = "操作结果不能为空")
    private String result;

    /**
     * 详细信息
     */
    private String details;

    /**
     * 额外数据
     */
    private Object extraData;
    
    /**
     * 构造函数（自动生成日志ID和操作时间）
     */
    public AuditLog(String userNo, String username, String action, String resource, String ipAddress, String userAgent, String result, String details, Object extraData) {
        this.logId = java.util.UUID.randomUUID().toString();
        this.userNo = userNo;
        this.username = username;
        this.action = action;
        this.resource = resource;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.result = result;
        this.details = details;
        this.actionTime = LocalDateTime.now();
        this.extraData = extraData;
    }
}