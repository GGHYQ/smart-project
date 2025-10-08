package com.enterprise.scaffold.config;

import lombok.extern.slf4j.Slf4j;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.codec.JsonJacksonCodec;
import org.redisson.config.Config;
import org.redisson.config.SentinelServersConfig;
import org.redisson.config.SingleServerConfig;
import org.redisson.config.TransportMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Redisson配置类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Configuration
public class RedissonConfig {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private Integer redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("${spring.data.redis.database:0}")
    private Integer redisDatabase;

    @Value("${spring.data.redis.sentinel.master:}")
    private String sentinelMaster;

    @Value("${spring.data.redis.sentinel.nodes:}")
    private String sentinelNodes;

    /**
     * 开发环境 - 单机模式Redisson客户端
     */
    @Bean
    @ConditionalOnProperty(name = "spring.profiles.active", havingValue = "dev")
    public RedissonClient redissonClientDev() {
        Config config = new Config();
        
        String address = String.format("redis://%s:%d", redisHost, redisPort);
        SingleServerConfig singleServerConfig = config.useSingleServer()
                .setAddress(address)
                .setDatabase(redisDatabase)
                .setConnectionPoolSize(50)
                .setConnectionMinimumIdleSize(10)
                .setIdleConnectionTimeout(10000)
                .setConnectTimeout(10000)
                .setTimeout(3000)
                .setRetryAttempts(3)
                .setRetryInterval(1500)
                .setPingConnectionInterval(30000) // 心跳检测
                .setKeepAlive(true); // 保持连接

        if (StringUtils.hasText(redisPassword)) {
            singleServerConfig.setPassword(redisPassword);
        }
        
        // 编解码器配置
        config.setCodec(new org.redisson.codec.JsonJacksonCodec());
        
        // 线程池配置
        config.setThreads(16);
        config.setNettyThreads(32);

        log.info("初始化Redisson单机模式 - 地址: {}, 数据库: {}", address, redisDatabase);
        return Redisson.create(config);
    }

    /**
     * 生产环境 - 哨兵模式Redisson客户端
     */
    @Bean
    @ConditionalOnProperty(name = "spring.profiles.active", havingValue = "prod")
    public RedissonClient redissonClientProd() {
        Config config = new Config();
        
        SentinelServersConfig sentinelServersConfig = config.useSentinelServers()
                .setMasterName(sentinelMaster)
                .setDatabase(redisDatabase)
                .setMasterConnectionPoolSize(100)
                .setSlaveConnectionPoolSize(100)
                .setMasterConnectionMinimumIdleSize(20)
                .setSlaveConnectionMinimumIdleSize(20)
                .setIdleConnectionTimeout(10000)
                .setConnectTimeout(10000)
                .setTimeout(3000)
                .setRetryAttempts(3)
                .setRetryInterval(1500)
                .setPingConnectionInterval(30000) // 心跳检测
                .setKeepAlive(true) // 保持连接
                .setScanInterval(2000) // 哨兵扫描间隔
                .setCheckSentinelsList(false) // 不检查哨兵列表
//                .setMasterOnlyWrite(true) // 只在主节点写入
                .setReadMode(org.redisson.config.ReadMode.SLAVE) // 从节点读取
                .setSubscriptionMode(org.redisson.config.SubscriptionMode.MASTER)
                .setFailedSlaveReconnectionInterval(3000) // 从节点重连间隔
                .setFailedSlaveCheckInterval(60000); // 从节点检查间隔

        // 添加哨兵节点
        if (StringUtils.hasText(sentinelNodes)) {
            String[] nodes = sentinelNodes.split(",");
            for (String node : nodes) {
                sentinelServersConfig.addSentinelAddress("redis://" + node.trim());
            }
        }

        if (StringUtils.hasText(redisPassword)) {
            sentinelServersConfig.setPassword(redisPassword);
        }
        
        // 编解码器配置
        config.setCodec(new JsonJacksonCodec());
        
        // 线程池配置 - 生产环境更大的线程数
        config.setThreads(32);
        config.setNettyThreads(64);
        
        // 传输加密
        config.setTransportMode(TransportMode.NIO);

        log.info("初始化Redisson哨兵模式 - 主节点: {}, 哨兵节点: {}, 数据库: {}", 
                sentinelMaster, sentinelNodes, redisDatabase);
        return Redisson.create(config);
    }
}