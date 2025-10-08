package com.enterprise.scaffold.common.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Kafka消息生产者
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaMessageProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * 发送消息
     * @param topic 主题
     * @param message 消息内容
     */
    public void sendMessage(String topic, Object message) {
        sendMessage(topic, UUID.randomUUID().toString(), message);
    }

    /**
     * 发送消息（带键）
     * @param topic 主题
     * @param key 消息键
     * @param message 消息内容
     */
    public void sendMessage(String topic, String key, Object message) {
        try {
            kafkaTemplate.executeInTransaction(kt -> {
                CompletableFuture<SendResult<String, Object>> future = kt.send(topic, key, message);
                future.whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("消息发送成功 - Topic: {}, Key: {}, Offset: {}, Partition: {}",
                                topic, key, result.getRecordMetadata().offset(),
                                result.getRecordMetadata().partition());
                    } else {
                        log.error("消息发送失败 - Topic: {}, Key: {}, Message: {} 错误: {}", topic, key, message, ex.getMessage(), ex);
                    }
                });
                return true;
            });
        } catch (Exception e) {
            log.error("发送消息异常 - Topic: {}, Key: {}, message:{}", topic, key, message, e);
            throw new RuntimeException("消息发送失败", e);
        }
    }

    /**
     * 发送用户事件消息
     * @param event 事件对象
     */
    public void sendUserEvent(UserEvent event) {
        sendMessage("user-events", String.valueOf(event.getUserNo()), event);
    }

    /**
     * 发送系统事件消息
     * @param event 事件对象
     */
    public void sendSystemEvent(SystemEvent event) {
        sendMessage("system-events", event.getEventType(), event);
    }

    /**
     * 发送订单事件消息
     * @param event 事件对象
     */
    public void sendOrderEvent(OrderEvent event) {
        sendMessage("order-events", String.valueOf(event.getOrderId()), event);
    }

    /**
     * 发送通知消息
     * @param notification 通知对象
     */
    public void sendNotification(NotificationMessage notification) {
        sendMessage("notifications", String.valueOf(notification.getUserNo()), notification);
    }

    /**
     * 发送审计日志
     * @param auditLog 审计日志对象
     */
    public void sendAuditLog(AuditLog auditLog) {
        sendMessage("audit-logs", String.valueOf(auditLog.getUserNo()), auditLog);
    }
}