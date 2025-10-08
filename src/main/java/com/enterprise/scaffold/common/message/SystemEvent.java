package com.enterprise.scaffold.common.message;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 系统事件消息
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemEvent {

    /**
     * 事件ID
     */
    @NotBlank(message = "事件ID不能为空")
    private String eventId;

    /**
     * 事件类型
     */
    @NotBlank(message = "事件类型不能为空")
    private String eventType;

    /**
     * 事件内容
     */
    @NotBlank(message = "事件内容不能为空")
    private String content;

    /**
     * 事件时间
     */
    @NotNull(message = "事件时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime eventTime;

    /**
     * 事件来源
     */
    @NotBlank(message = "事件来源不能为空")
    private String source;

    /**
     * 严重级别
     */
    @NotBlank(message = "严重级别不能为空")
    private String severity;

    /**
     * 额外数据
     */
    private Object extraData;
    
    /**
     * 构造函数（自动生成事件ID和时间）
     */
    public SystemEvent(String eventType, String content, String source, String severity, Object extraData) {
        this.eventId = java.util.UUID.randomUUID().toString();
        this.eventType = eventType;
        this.content = content;
        this.source = source;
        this.severity = severity;
        this.eventTime = LocalDateTime.now();
        this.extraData = extraData;
    }
    
    /**
     * 获取事件ID
     * @return 事件ID
     */
    public String getEventId() {
        return eventId;
    }
    
    /**
     * 获取事件类型
     * @return 事件类型
     */
    public String getEventType() {
        return eventType;
    }
    
    /**
     * 获取事件内容
     * @return 事件内容
     */
    public String getContent() {
        return content;
    }
    
    /**
     * 获取事件时间
     * @return 事件时间
     */
    public LocalDateTime getEventTime() {
        return eventTime;
    }
    
    /**
     * 获取事件来源
     * @return 事件来源
     */
    public String getSource() {
        return source;
    }
    
    /**
     * 获取严重级别
     * @return 严重级别
     */
    public String getSeverity() {
        return severity;
    }
    
    /**
     * 获取额外数据
     * @return 额外数据
     */
    public Object getExtraData() {
        return extraData;
    }
}