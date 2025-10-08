package com.enterprise.scaffold;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 企业级脚手架启动类
 * 
 * @author 架构师团队
 * @version 1.0.0
 * @since 2024-01-01
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableConfigurationProperties
public class SmartScaffoldApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartScaffoldApplication.class, args);
    }
}