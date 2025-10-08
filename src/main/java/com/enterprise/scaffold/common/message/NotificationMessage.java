package com.enterprise.scaffold.common.message;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 通知消息
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {

    /**
     * 消息ID
     */
    @NotBlank(message = "消息ID不能为空")
    private String messageId;

    /**
     * 用户ID
     */
    @NotNull(message = "用户账号不能为空")
    private String userNo;

    /**
     * 通知类型
     */
    @NotBlank(message = "通知类型不能为空")
    private String type;

    /**
     * 通知标题
     */
    @NotBlank(message = "通知标题不能为空")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "通知内容不能为空")
    private String content;

    /**
     * 发送时间
     */
    @NotNull(message = "发送时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime sendTime;

    /**
     * 发送渠道
     */
    @NotBlank(message = "发送渠道不能为空")
    private String channel;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 额外数据
     */
    private Object extraData;
    
    /**
     * 构造函数（自动生成消息ID和发送时间）
     */
    public NotificationMessage(String userNo, String type, String title, String content, String channel, Integer priority, Object extraData) {
        this.messageId = java.util.UUID.randomUUID().toString();
        this.userNo = userNo;
        this.type = type;
        this.title = title;
        this.content = content;
        this.channel = channel;
        this.priority = priority;
        this.sendTime = LocalDateTime.now();
        this.extraData = extraData;
    }
}