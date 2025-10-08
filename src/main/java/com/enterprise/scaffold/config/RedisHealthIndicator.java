package com.enterprise.scaffold.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

import java.util.Properties;

/**
 * Redis健康检查指示器
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisHealthIndicator implements HealthIndicator {

    private final RedisConnectionFactory redisConnectionFactory;

    @Override
    public Health health() {
        try {
            RedisConnection connection = redisConnectionFactory.getConnection();
            
            if (connection == null) {
                return Health.down()
                        .withDetail("error", "无法获取Redis连接")
                        .build();
            }

            // 执行ping命令
            String response = connection.ping();
            if (!"PONG".equals(response)) {
                return Health.down()
                        .withDetail("error", "Redis ping响应异常: " + response)
                        .build();
            }

            // 获取Redis信息
            Properties info = connection.info();
            
            Health.Builder healthBuilder = Health.up()
                    .withDetail("version", info.getProperty("redis_version"))
                    .withDetail("mode", info.getProperty("redis_mode", "standalone"))
                    .withDetail("connected_clients", info.getProperty("connected_clients"))
                    .withDetail("used_memory_human", info.getProperty("used_memory_human"))
                    .withDetail("used_memory_peak_human", info.getProperty("used_memory_peak_human"))
                    .withDetail("total_commands_processed", info.getProperty("total_commands_processed"))
                    .withDetail("instantaneous_ops_per_sec", info.getProperty("instantaneous_ops_per_sec"))
                    .withDetail("keyspace_hits", info.getProperty("keyspace_hits"))
                    .withDetail("keyspace_misses", info.getProperty("keyspace_misses"));

            // 计算命中率
            String hits = info.getProperty("keyspace_hits", "0");
            String misses = info.getProperty("keyspace_misses", "0");
            long totalHits = Long.parseLong(hits);
            long totalMisses = Long.parseLong(misses);
            
            if (totalHits + totalMisses > 0) {
                double hitRate = (double) totalHits / (totalHits + totalMisses) * 100;
                healthBuilder.withDetail("hit_rate_percent", String.format("%.2f%%", hitRate));
            }

            connection.close();
            return healthBuilder.build();
            
        } catch (Exception e) {
            log.error("Redis健康检查失败", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .withException(e)
                    .build();
        }
    }
}