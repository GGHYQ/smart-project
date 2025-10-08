package com.enterprise.scaffold.common.message;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * 订单事件消息
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private String userNo;

    /**
     * 事件类型
     */
    @NotBlank(message = "事件类型不能为空")
    private String eventType;

    /**
     * 订单状态
     */
    @NotBlank(message = "订单状态不能为空")
    private String status;

    /**
     * 事件时间
     */
    @NotNull(message = "事件时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime eventTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 额外数据
     */
    private Object extraData;
    
    /**
     * 构造函数（自动设置事件时间）
     */
    public OrderEvent(Long orderId, String userNo, String eventType, String status, String remark, Object extraData) {
        this.orderId = orderId;
        this.userNo = userNo;
        this.eventType = eventType;
        this.status = status;
        this.remark = remark;
        this.eventTime = LocalDateTime.now();
        this.extraData = extraData;
    }
}