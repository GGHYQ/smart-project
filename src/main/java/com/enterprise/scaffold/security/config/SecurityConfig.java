package com.enterprise.scaffold.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * @author hu
 * @version 1.0
 * @description 安全配置
 * @date 2025/9/19 03:45:35
 */
@Configuration
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder bcryptPasswordEncoder(){
        return new BCryptPasswordEncoder(12);
    }
}
