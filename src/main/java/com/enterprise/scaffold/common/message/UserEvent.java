package com.enterprise.scaffold.common.message;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * 用户事件消息
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {

    /**
     * 用户账号
     */
    private String userNo;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 事件内容
     */
    private String content;

    /**
     * 事件时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime eventTime;

    /**
     * 事件来源
     */
    private String source;

    /**
     * 事件ID
     */
    private String eventId;

    /**
     * 额外数据
     */
    private Object extraData;
}