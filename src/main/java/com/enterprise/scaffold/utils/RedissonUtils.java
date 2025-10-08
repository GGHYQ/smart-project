package com.enterprise.scaffold.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.*;
import org.redisson.api.listener.MessageListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Redisson工具类
 * 提供分布式锁、分布式集合等功能
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonUtils {

    private final RedissonClient redissonClient;

    /**
     * 获取可重入锁
     * @param lockKey 锁的key
     * @return RLock
     */
    public RLock getLock(String lockKey) {
        if (lockKey == null || lockKey.trim().isEmpty()) {
            throw new IllegalArgumentException("锁key不能为空");
        }
        return redissonClient.getLock(lockKey);
    }

    /**
     * 获取公平锁
     * @param lockKey 锁的key
     * @return RLock
     */
    public RLock getFairLock(String lockKey) {
        if (lockKey == null || lockKey.trim().isEmpty()) {
            throw new IllegalArgumentException("锁key不能为空");
        }
        return redissonClient.getFairLock(lockKey);
    }

    /**
     * 获取读写锁
     * @param lockKey 锁的key
     * @return RReadWriteLock
     */
    public RReadWriteLock getReadWriteLock(String lockKey) {
        if (lockKey == null || lockKey.trim().isEmpty()) {
            throw new IllegalArgumentException("锁key不能为空");
        }
        return redissonClient.getReadWriteLock(lockKey);
    }

    /**
     * 尝试获取锁
     * @param lockKey 锁的key
     * @param timeout 等待时间
     * @param leaseTime 锁持有时间
     * @param unit 时间单位
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, long timeout, long leaseTime, TimeUnit unit) {
        if (lockKey == null || lockKey.trim().isEmpty()) {
            throw new IllegalArgumentException("锁key不能为空");
        }
        if (timeout < 0 || leaseTime <= 0) {
            throw new IllegalArgumentException("时间参数不合法");
        }
        
        RLock lock = getLock(lockKey);
        try {
            boolean acquired = lock.tryLock(timeout, leaseTime, unit);
            if (acquired) {
                log.debug("获取锁成功: {}", lockKey);
            } else {
                log.debug("获取锁失败: {}", lockKey);
            }
            return acquired;
        } catch (InterruptedException e) {
            log.error("获取锁被中断: {}", lockKey, e);
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            log.error("获取锁异常: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放锁
     * @param lockKey 锁的key
     */
    public void unlock(String lockKey) {
        if (lockKey == null || lockKey.trim().isEmpty()) {
            log.warn("释放锁失败：锁key不能为空");
            return;
        }
        
        try {
            RLock lock = getLock(lockKey);
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("释放锁成功: {}", lockKey);
            } else {
                log.warn("当前线程不持有锁，无法释放: {}", lockKey);
            }
        } catch (Exception e) {
            log.error("释放锁异常: {}", lockKey, e);
        }
    }

    /**
     * 获取信号量
     * @param key 信号量key
     * @return RSemaphore
     */
    public RSemaphore getSemaphore(String key) {
        return redissonClient.getSemaphore(key);
    }

    /**
     * 获取倒计时闩
     * @param key 倒计时闩key
     * @return RCountDownLatch
     */
    public RCountDownLatch getCountDownLatch(String key) {
        return redissonClient.getCountDownLatch(key);
    }

    /**
     * 获取限流器
     * @param key 限流器key
     * @return RRateLimiter
     */
    public RRateLimiter getRateLimiter(String key) {
        return redissonClient.getRateLimiter(key);
    }

    /**
     * 设置限流器
     * @param key 限流器key
     * @param rate 速率
     * @param rateInterval 速率间隔
     * @param rateType 速率类型
     */
    public void setRateLimiter(String key, long rate, long rateInterval, RateType rateType) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("限流器key不能为空");
        }
        if (rate <= 0 || rateInterval <= 0) {
            throw new IllegalArgumentException("速率和间隔必须大于0");
        }
        
        try {
            RRateLimiter rateLimiter = getRateLimiter(key);
            rateLimiter.trySetRate(rateType, rate, rateInterval, RateIntervalUnit.SECONDS);
            log.info("设置限流器 - key: {}, rate: {}, interval: {}, type: {}", 
                    key, rate, rateInterval, rateType);
        } catch (Exception e) {
            log.error("设置限流器失败 - key: {}", key, e);
        }
    }

    /**
     * 尝试获取许可
     * @param key 限流器key
     * @param permits 许可数量
     * @return 是否获取成功
     */
    public boolean tryAcquire(String key, int permits) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("限流器key不能为空");
        }
        if (permits <= 0) {
            throw new IllegalArgumentException("许可数量必须大于0");
        }
        
        try {
            RRateLimiter rateLimiter = getRateLimiter(key);
            boolean acquired = rateLimiter.tryAcquire(permits);
            if (!acquired) {
                log.debug("限流器获取许可失败 - key: {}, permits: {}", key, permits);
            }
            return acquired;
        } catch (Exception e) {
            log.error("限流器获取许可异常 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 获取分布式Set
     * @param key Set的key
     * @return RSet
     */
    public <T> RSet<T> getSet(String key) {
        return redissonClient.getSet(key);
    }

    /**
     * 获取分布式List
     * @param key List的key
     * @return RList
     */
    public <T> RList<T> getList(String key) {
        return redissonClient.getList(key);
    }

    /**
     * 获取分布式Map
     * @param key Map的key
     * @return RMap
     */
    public <K, V> RMap<K, V> getMap(String key) {
        return redissonClient.getMap(key);
    }

    /**
     * 获取分布式队列
     * @param key 队列的key
     * @return RQueue
     */
    public <T> RQueue<T> getQueue(String key) {
        return redissonClient.getQueue(key);
    }

    /**
     * 获取分布式阻塞队列
     * @param key 队列的key
     * @return RBlockingQueue
     */
    public <T> RBlockingQueue<T> getBlockingQueue(String key) {
        return redissonClient.getBlockingQueue(key);
    }

    /**
     * 获取分布式延迟队列
     * @param key 队列的key
     * @return RDelayedQueue
     */
    public <T> RDelayedQueue<T> getDelayedQueue(String key) {
        RBlockingQueue<T> blockingQueue = getBlockingQueue(key);
        return redissonClient.getDelayedQueue(blockingQueue);
    }

    /**
     * 发布消息
     * @param topicName 主题名称
     * @param message 消息内容
     */
    public void publish(String topicName, Object message) {
        if (topicName == null || topicName.trim().isEmpty()) {
            throw new IllegalArgumentException("主题名称不能为空");
        }
        if (message == null) {
            log.warn("发布空消息到主题: {}", topicName);
            return;
        }
        
        try {
            RTopic topic = redissonClient.getTopic(topicName);
            topic.publish(message);
            log.debug("发布消息到主题: {} - 消息: {}", topicName, message);
        } catch (Exception e) {
            log.error("发布消息失败 - topic: {}", topicName, e);
        }
    }

    /**
     * 订阅消息
     * @param topicName 主题名称
     * @param listener 消息监听器
     */
    public void subscribe(String topicName, MessageListener<Object> listener) {
        if (topicName == null || topicName.trim().isEmpty()) {
            throw new IllegalArgumentException("主题名称不能为空");
        }
        if (listener == null) {
            throw new IllegalArgumentException("消息监听器不能为空");
        }
        
        try {
            RTopic topic = redissonClient.getTopic(topicName);
            topic.addListener(Object.class, listener);
            log.info("订阅主题: {}", topicName);
        } catch (Exception e) {
            log.error("订阅主题失败 - topic: {}", topicName, e);
        }
    }

    /**
     * 获取布隆过滤器
     * @param key 布隆过滤器key
     * @return RBloomFilter
     */
    public <T> RBloomFilter<T> getBloomFilter(String key) {
        return redissonClient.getBloomFilter(key);
    }

    /**
     * 初始化布隆过滤器
     * @param key 布隆过滤器key
     * @param expectedInsertions 预期插入数量
     * @param falseProbability 误判率
     */
    public <T> void initBloomFilter(String key, long expectedInsertions, double falseProbability) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("布隆过滤器key不能为空");
        }
        if (expectedInsertions <= 0) {
            throw new IllegalArgumentException("预期插入数量必须大于0");
        }
        if (falseProbability <= 0 || falseProbability >= 1) {
            throw new IllegalArgumentException("误判率必须在(0,1)区间内");
        }
        
        try {
            RBloomFilter<T> bloomFilter = getBloomFilter(key);
            bloomFilter.tryInit(expectedInsertions, falseProbability);
            log.info("初始化布隆过滤器 - key: {}, expectedInsertions: {}, falseProbability: {}", 
                    key, expectedInsertions, falseProbability);
        } catch (Exception e) {
            log.error("初始化布隆过滤器失败 - key: {}", key, e);
        }
    }

    /**
     * 执行Lua脚本
     * @param script Lua脚本
     * @param mode 执行模式
     * @param returnType 返回类型
     * @param keys 键列表
     * @param args 参数列表
     * @return 执行结果
     */
    public <T> T eval(String script, RScript.Mode mode, RScript.ReturnType returnType,
                      List<Object> keys, Object... args) {
        if (script == null || script.trim().isEmpty()) {
            throw new IllegalArgumentException("Lua脚本不能为空");
        }
        if (mode == null) {
            throw new IllegalArgumentException("执行模式不能为空");
        }
        if (returnType == null) {
            throw new IllegalArgumentException("返回类型不能为空");
        }
        
        try {
            RScript rScript = redissonClient.getScript();
            return rScript.eval(mode, script, returnType, keys, args);
        } catch (Exception e) {
            log.error("执行Lua脚本失败 - script: {}", script, e);
            throw new RuntimeException("Lua脚本执行失败", e);
        }
    }

    /**
     * 执行Lua脚本（简化版本）
     * @param script Lua脚本
     * @param keys 键列表
     * @param args 参数列表
     * @return 执行结果
     */
    public <T> T evalScript(String script, List<Object> keys, Object... args) {
        return eval(script, RScript.Mode.READ_WRITE, RScript.ReturnType.VALUE, keys, args);
    }

    /**
     * 执行只读Lua脚本
     * @param script Lua脚本
     * @param keys 键列表
     * @param args 参数列表
     * @return 执行结果
     */
    public <T> T evalReadOnly(String script, List<Object> keys, Object... args) {
        return eval(script, RScript.Mode.READ_ONLY, RScript.ReturnType.VALUE, keys, args);
    }

    /**
     * 检查Redis连接状态
     * @return 是否连接正常
     */
    public boolean isConnected() {
        try {
            // 使用更稳定的连接检查方式
            RBucket<String> testBucket = redissonClient.getBucket("__connection_test__");
            testBucket.set("test", Duration.ofSeconds(1));
            return "test".equals(testBucket.get());
        } catch (Exception e) {
            log.error("Redis连接检查失败", e);
            return false;
        }
    }

    /**
     * 获取分布式原子整数
     * @param key 键
     * @return RAtomicLong
     */
    public RAtomicLong getAtomicLong(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("键不能为空");
        }
        return redissonClient.getAtomicLong(key);
    }

    /**
     * 获取分布式原子双精度数
     * @param key 键
     * @return RAtomicDouble
     */
    public RAtomicDouble getAtomicDouble(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("键不能为空");
        }
        return redissonClient.getAtomicDouble(key);
    }

    /**
     * 获取分布式数据桶
     * @param key 桶的key
     * @return RBucket
     */
    public <T> RBucket<T> getBucket(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("键不能为空");
        }
        return redissonClient.getBucket(key);
    }

    /**
     * 关闭Redisson客户端
     */
    public void shutdown() {
        if (!redissonClient.isShutdown()) {
            redissonClient.shutdown();
            log.info("Redisson客户端已关闭");
        }
    }
}