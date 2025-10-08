package com.enterprise.scaffold.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.transaction.KafkaTransactionManager;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.Map;

/**
 * Kafka配置类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@EnableKafka
@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Value("${spring.kafka.consumer.group-id}")
    private String groupId;

    @Value("${spring.kafka.producer.transaction-id-prefix}")
    private String transactionPrefix;

    @Value("${spring.kafka.consumer.properties.spring.json.trusted.packages}")
    private String jsonTrustedPackages;

    /**
     * Kafka管理客户端配置
     */
    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        log.info("初始化Kafka管理客户端 - 服务器: {}", bootstrapServers);
        return new KafkaAdmin(configs);
    }


    /**
     * 生产者工厂配置（支持事务）
     */
    @Bean
    public ProducerFactory<String, Object> producerFactory(KafkaProperties kafkaProperties, ObjectMapper objectMapper, SslBundles sslBundles) {
        Map<String, Object> props = new HashMap<>(kafkaProperties.getProducer().buildProperties(sslBundles));
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        // 幂等性、批量、压缩等参数建议在 yml 配置
        DefaultKafkaProducerFactory<String, Object> stringObjectDefaultKafkaProducerFactory =
                new DefaultKafkaProducerFactory<>(props, new StringSerializer(), new JsonSerializer<>(objectMapper));
        stringObjectDefaultKafkaProducerFactory.setTransactionIdPrefix(transactionPrefix);
        return stringObjectDefaultKafkaProducerFactory;
    }

    /**
     * KafkaTemplate 配置（支持事务）
     */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        KafkaTemplate<String, Object> kafkaTemplate = new KafkaTemplate<>(producerFactory);
        // 可选：设置默认topic
        // kafkaTemplate.setDefaultTopic("default-topic");
        return kafkaTemplate;
    }

    /**
     * 消费者工厂配置
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory(KafkaProperties kafkaProperties, ObjectMapper objectMapper , SslBundles sslBundles) {

        Map<String, Object> props = new HashMap<>(kafkaProperties.getConsumer().buildProperties(sslBundles));
        // 生产环境建议指定包名
        JsonDeserializer<Object> jsonDeserializer = new JsonDeserializer<>(objectMapper);
        jsonDeserializer.trustedPackages(jsonTrustedPackages);
//        jsonDeserializer.setUseTypeHeaders(false);
//        jsonDeserializer.setUseTypeMapperForKey(true);

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), jsonDeserializer);
    }

    /**
     * 死信队列配置
     */
    @Bean
    public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(KafkaTemplate<String, Object> kafkaTemplate) {
        // 默认死信topic为原topic+".DLT"
        return new DeadLetterPublishingRecoverer(kafkaTemplate);
    }

    /**
     * KafkaListener 容器工厂配置（支持批量、手动提交、异常处理、死信队列、事务等）
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> consumerFactory,
            DeadLetterPublishingRecoverer deadLetterPublishingRecoverer,
            KafkaTransactionManager<String, Object> kafkaTransactionManager) {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        // 批量消费
        factory.setBatchListener(true);
        // 手动 ack
        factory.getContainerProperties().setAckMode(org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL);
        // 并发线程数
        factory.setConcurrency(3);
        // 消费异常处理（重试3次，间隔1秒，失败后投递死信队列）
        factory.setCommonErrorHandler(new DefaultErrorHandler(
                deadLetterPublishingRecoverer,
                new FixedBackOff(1000L, 3)
        ));
        // 事务支持（如果需要）
         factory.getContainerProperties().setTransactionManager(kafkaTransactionManager);
        return factory;
    }

    /**
     * Kafka事务管理器（可选）
     */
    @Bean
    public KafkaTransactionManager<String, Object> kafkaTransactionManager(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTransactionManager<>(producerFactory);
    }

    /**
     * 创建系统相关主题
     */
    @Bean
    public NewTopic userEventTopic() {
        return new NewTopic("user-events", 3, (short) 1);
    }

    @Bean
    public NewTopic systemEventTopic() {
        return new NewTopic("system-events", 3, (short) 1);
    }

    @Bean
    public NewTopic orderEventTopic() {
        return new NewTopic("order-events", 6, (short) 1);
    }

    @Bean
    public NewTopic notificationTopic() {
        return new NewTopic("notifications", 3, (short) 1);
    }

    @Bean
    public NewTopic auditLogTopic() {
        return new NewTopic("audit-logs", 3, (short) 1);
    }
}