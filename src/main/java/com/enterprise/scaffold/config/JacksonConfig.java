package com.enterprise.scaffold.config;

import com.enterprise.scaffold.utils.JacksonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author hu
 * @version 1.0
 * @description json 格式化配置
 * @date 2025/9/13 15:14:55
 */
@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return JacksonUtils.getGlobalMapper();
    }
}
