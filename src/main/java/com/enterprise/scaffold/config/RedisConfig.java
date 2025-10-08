package com.enterprise.scaffold.config;

import com.enterprise.scaffold.utils.JacksonUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis配置类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Configuration
@EnableCaching
public class RedisConfig{

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisSerializer<Object> serializer = redisSerializer();
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(serializer);
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashValueSerializer(serializer);
        redisTemplate.afterPropertiesSet();
        // 关闭事务支持，使用Redisson分布式锁替代
        redisTemplate.setEnableTransactionSupport(false);
        return redisTemplate;
    }

    @Bean
    public RedisSerializer<Object> redisSerializer() {
        // 基于全局 ob 定制
        ObjectMapper objectMapper = JacksonUtils.createCustomMapper(ob -> {
            //必须设置，否则无法将JSON转化为对象，会转化成Map类型
            ob.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL);
//            ob.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
//            // 只允许特定包下的类型，防止反序列化漏洞
//            PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
//                    .allowIfSubType("com") // 替换为你的包名
//                    .build();
//            ob.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL);
              // 禁用将日期序列化为时间戳的行为
//            ob.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        });

        //创建JSON序列化器
        return new Jackson2JsonRedisSerializer<>(objectMapper, Object.class);
    }


    /**
     * 缓存管理器配置
     */
    @Bean
    @Primary
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 默认缓存配置
        RedisCacheConfiguration defaultCacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1)) // 默认1小时过期
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(redisSerializer()))
                .disableCachingNullValues() // 不缓存null值
                .computePrefixWith(cacheName -> "cache:" + cacheName + ":"); // 设置缓存key前缀

        // 不同业务的缓存配置
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
        
        // 用户缓存：30分钟
        cacheConfigurations.put("user", defaultCacheConfig.entryTtl(Duration.ofMinutes(30)));
        
        // 系统配置缓存：6小时
        cacheConfigurations.put("config", defaultCacheConfig.entryTtl(Duration.ofHours(6)));
        
        // 字典缓存：12小时
        cacheConfigurations.put("dict", defaultCacheConfig.entryTtl(Duration.ofHours(12)));
        
        // 权限缓存：2小时
        cacheConfigurations.put("permission", defaultCacheConfig.entryTtl(Duration.ofHours(2)));
        
        // 临时缓存：5分钟
        cacheConfigurations.put("temp", defaultCacheConfig.entryTtl(Duration.ofMinutes(5)));
        
        // 页面缓存：15分钟
        cacheConfigurations.put("page", defaultCacheConfig.entryTtl(Duration.ofMinutes(15)));

        log.info("缓存管理器配置完成 - 默认TTL: 1小时, 缓存类型: {}", cacheConfigurations.keySet());
        
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultCacheConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }

    /**
     * 自定义缓存key生成策略
     */
    @Bean
    public KeyGenerator keyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder();
            sb.append(target.getClass().getSimpleName()).append(":");
            sb.append(method.getName()).append(":");
            for (Object param : params) {
                if (param != null) {
                    sb.append(param).append(":");
                }
            }
            String key = sb.toString();
            log.debug("生成缓存key: {}", key);
            return key;
        };
    }

}