package com.enterprise.scaffold.utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.connection.DefaultedRedisConnection;
import org.springframework.data.redis.connection.RedisConnectionCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;


import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 * 
 * @author 架构师团队
 * @version 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtils {

    private final RedisTemplate<String, Object> redisTemplate;

    // =============================common============================

    /**
     * 指定缓存失效时间
     * @param key 键
     * @param time 时间(秒)
     */
    public boolean expire(String key, long time) {
        if (StringUtils.isEmpty(key)) {
            log.warn("设置过期时间失败：key不能为空");
            return false;
        }
        try {
            if (time > 0) {
                return Boolean.TRUE.equals(redisTemplate.expire(key, time, TimeUnit.SECONDS));
            }
            return true;
        } catch (Exception e) {
            log.error("设置过期时间失败 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 根据key 获取过期时间
     * @param key 键 不能为null
     * @return 时间(秒) 返回0代表为永久有效
     */
    public long getExpire(String key) {
        if (StringUtils.isEmpty(key)) {
            log.warn("获取过期时间失败：key不能为空");
            return -2; // key不存在
        }
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("获取过期时间失败 - key: {}", key, e);
            return -2;
        }
    }

    /**
     * 判断key是否存在
     * @param key 键
     * @return true 存在 false不存在
     */
    public boolean hasKey(String key) {
        if (StringUtils.isEmpty(key)) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            log.error("判断key是否存在失败 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 删除缓存
     * @param key 可以传一个值 或多个
     */
    public void del(String... key) {
        if (key != null && key.length > 0) {
            try {
                if (key.length == 1) {
                    redisTemplate.delete(key[0]);
                } else {
                    redisTemplate.delete(Arrays.asList(key));
                }
                log.debug("删除缓存key: {}", Arrays.toString(key));
            } catch (Exception e) {
                log.error("删除缓存失败 - keys: {}", Arrays.toString(key), e);
            }
        }
    }

    // ============================String=============================

    /**
     * 普通缓存获取
     * @param key 键
     * @return 值
     */
    public String get(String key) {
        if (key == null || key.trim().isEmpty()) {
            log.warn("获取缓存失败：key不能为空");
            return null;
        }
        try {
            return (String) redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取缓存失败 - key: {}", key, e);
            return null;
        }
    }

    /**
     * 普通缓存放入
     * @param key 键
     * @param value 值
     * @return true成功 false失败
     */
    public boolean set(String key, String value) {
        if (StringUtils.isEmpty(key)) {
            log.warn("设置缓存失败：key不能为空");
            return false;
        }
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置缓存失败 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 普通缓存放入并设置时间
     * @param key 键
     * @param value 值
     * @param time 时间(秒) time要大于0 如果time小于等于0 将设置无限期
     * @return true成功 false 失败
     */
    public boolean set(String key, String value, long time) {
        try {
            if (time > 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            log.error("设置缓存失败", e);
            return false;
        }
    }

    /**
     * 递增
     * @param key 键
     * @param delta 要增加几(大于0)
     */
    public long incr(String key, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递增因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减
     * @param key 键
     * @param delta 要减少几(小于0)
     */
    public long decr(String key, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递减因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, -delta);
    }

    // ================================Map=================================

    /**
     * HashGet
     * @param key 键 不能为null
     * @param item 项 不能为null
     */
    public Object hget(String key, String item) {
        return redisTemplate.opsForHash().get(key, item);
    }

    /**
     * 获取hashKey对应的所有键值
     * @param key 键
     * @return 对应的多个键值
     */
    public Map<Object, Object> hmget(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * HashSet
     * @param key 键
     * @param map 对应多个键值
     */
    public boolean hmset(String key, Map<String, Object> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            return true;
        } catch (Exception e) {
            log.error("设置Hash缓存失败", e);
            return false;
        }
    }

    /**
     * HashSet 并设置时间
     * @param key 键
     * @param map 对应多个键值
     * @param time 时间(秒)
     * @return true成功 false失败
     */
    public boolean hmset(String key, Map<String, Object> map, long time) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Hash缓存失败", e);
            return false;
        }
    }

    /**
     * 向一张hash表中放入数据,如果不存在将创建
     * @param key 键
     * @param item 项
     * @param value 值
     * @return true 成功 false失败
     */
    public boolean hset(String key, String item, Object value) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.error("设置Hash缓存失败", e);
            return false;
        }
    }

    /**
     * 向一张hash表中放入数据,如果不存在将创建
     * @param key 键
     * @param item 项
     * @param value 值
     * @param time 时间(秒) 注意:如果已存在的hash表有时间,这里将会替换原有的时间
     * @return true 成功 false失败
     */
    public boolean hset(String key, String item, Object value, long time) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Hash缓存失败", e);
            return false;
        }
    }

    /**
     * 删除hash表中的值
     * @param key 键 不能为null
     * @param item 项 可以使多个 不能为null
     */
    public void hdel(String key, Object... item) {
        redisTemplate.opsForHash().delete(key, item);
    }

    /**
     * 判断hash表中是否有该项的值
     * @param key 键 不能为null
     * @param item 项 不能为null
     * @return true 存在 false不存在
     */
    public boolean hHasKey(String key, String item) {
        return redisTemplate.opsForHash().hasKey(key, item);
    }

    // ============================set=============================

    /**
     * 根据key获取Set中的所有值
     * @param key 键
     */
    public Set<Object> sGet(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("获取Set缓存失败", e);
            return null;
        }
    }

    /**
     * 根据value从一个set中查询,是否存在
     * @param key 键
     * @param value 值
     * @return true 存在 false不存在
     */
    public boolean sHasKey(String key, Object value) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, value));
        } catch (Exception e) {
            log.error("查询Set缓存失败", e);
            return false;
        }
    }

    /**
     * 将数据放入set缓存
     * @param key 键
     * @param values 值 可以是多个
     * @return 成功个数
     */
    public long sSet(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            log.error("设置Set缓存失败", e);
            return 0;
        }
    }

    /**
     * 将set数据放入缓存
     * @param key 键
     * @param time 时间(秒)
     * @param values 值 可以是多个
     * @return 成功个数
     */
    public long sSetAndTime(String key, long time, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().add(key, values);
            if (time > 0) {
                expire(key, time);
            }
            return count;
        } catch (Exception e) {
            log.error("设置Set缓存失败", e);
            return 0;
        }
    }

    /**
     * 获取set缓存的长度
     * @param key 键
     */
    public long sGetSetSize(String key) {
        try {
            return redisTemplate.opsForSet().size(key);
        } catch (Exception e) {
            log.error("获取Set缓存长度失败", e);
            return 0;
        }
    }

    /**
     * 移除值为value的
     * @param key 键
     * @param values 值 可以是多个
     * @return 移除的个数
     */
    public long setRemove(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().remove(key, values);
            return count;
        } catch (Exception e) {
            log.error("移除Set缓存失败", e);
            return 0;
        }
    }

    // ===============================list=================================

    /**
     * 获取list缓存的内容
     * @param key 键
     * @param start 开始
     * @param end 结束 0 到 -1代表所有值
     */
    public List<Object> lGet(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            log.error("获取List缓存失败", e);
            return null;
        }
    }

    /**
     * 获取list缓存的长度
     * @param key 键
     */
    public long lGetListSize(String key) {
        try {
            return redisTemplate.opsForList().size(key);
        } catch (Exception e) {
            log.error("获取List缓存长度失败", e);
            return 0;
        }
    }

    /**
     * 通过索引 获取list中的值
     * @param key 键
     * @param index 索引 index>=0时， 0 表头，1 第二个元素，依次类推；index<0时，-1，表尾，-2倒数第二个元素，依次类推
     */
    public Object lGetIndex(String key, long index) {
        try {
            return redisTemplate.opsForList().index(key, index);
        } catch (Exception e) {
            log.error("获取List缓存元素失败", e);
            return null;
        }
    }

    /**
     * 将list放入缓存
     * @param key 键
     * @param value 值
     */
    public boolean lSet(String key, Object value) {
        try {
            redisTemplate.opsForList().rightPush(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置List缓存失败", e);
            return false;
        }
    }

    /**
     * 将list放入缓存
     * @param key 键
     * @param value 值
     * @param time 时间(秒)
     */
    public boolean lSet(String key, Object value, long time) {
        try {
            redisTemplate.opsForList().rightPush(key, value);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置List缓存失败", e);
            return false;
        }
    }

    /**
     * 将list放入缓存
     * @param key 键
     * @param value 值
     */
    public boolean lSet(String key, List<Object> value) {
        try {
            redisTemplate.opsForList().rightPushAll(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置List缓存失败", e);
            return false;
        }
    }

    /**
     * 将list放入缓存
     * @param key 键
     * @param value 值
     * @param time 时间(秒)
     */
    public boolean lSet(String key, List<Object> value, long time) {
        try {
            redisTemplate.opsForList().rightPushAll(key, value);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置List缓存失败", e);
            return false;
        }
    }

    /**
     * 根据索引修改list中的某条数据
     * @param key 键
     * @param index 索引
     * @param value 值
     */
    public boolean lUpdateIndex(String key, long index, Object value) {
        try {
            redisTemplate.opsForList().set(key, index, value);
            return true;
        } catch (Exception e) {
            log.error("更新List缓存失败", e);
            return false;
        }
    }

    /**
     * 移除N个值为value
     * @param key 键
     * @param count 移除多少个
     * @param value 值
     * @return 移除的个数
     */
    public long lRemove(String key, long count, Object value) {
        try {
            Long remove = redisTemplate.opsForList().remove(key, count, value);
            return remove;
        } catch (Exception e) {
            log.error("移除List缓存失败", e);
            return 0;
        }
    }

    /**
     * 分布式锁
     * @param key 锁的key
     * @param value 锁的value
     * @param expireTime 过期时间（毫秒）
     * @return 是否获取到锁
     */
    public boolean tryLock(String key, String value, long expireTime) {
        if (key == null || key.trim().isEmpty()) {
            log.warn("获取分布式锁失败：key不能为空");
            return false;
        }
        if (value == null || value.trim().isEmpty()) {
            log.warn("获取分布式锁失败：value不能为空");
            return false;
        }
        if (expireTime <= 0) {
            log.warn("获取分布式锁失败：过期时间必须大于0");
            return false;
        }
        
        try {
            // 修复后的Lua脚本：只有当key不存在时才设置
            String script = "return redis.call('set', KEYS[1], ARGV[1], 'PX', ARGV[2], 'NX')";
            DefaultRedisScript<String> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(script);
            redisScript.setResultType(String.class);
            
            String result = redisTemplate.execute(redisScript, Collections.singletonList(key), value, String.valueOf(expireTime));
            boolean success = "OK".equals(result);
            if (success) {
                log.debug("获取分布式锁成功 - key: {}", key);
            } else {
                log.debug("获取分布式锁失败 - key: {} (锁已被占用)", key);
            }
            return success;
        } catch (Exception e) {
            log.error("获取分布式锁失败 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     * @param key 锁的key
     * @param value 锁的value
     * @return 是否释放成功
     */
    public boolean releaseLock(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            log.warn("释放分布式锁失败：key不能为空");
            return false;
        }
        if (value == null || value.trim().isEmpty()) {
            log.warn("释放分布式锁失败：value不能为空");
            return false;
        }
        
        try {
            String script = "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                          "return redis.call('del', KEYS[1]) " +
                          "else " +
                          "return 0 " +
                          "end";
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(script);
            redisScript.setResultType(Long.class);
            
            Long result = redisTemplate.execute(redisScript, Collections.singletonList(key), value);
            boolean success = result != null && result == 1;
            if (success) {
                log.debug("释放分布式锁成功 - key: {}", key);
            } else {
                log.debug("释放分布式锁失败 - key: {} (锁不存在或已被其他线程释放)", key);
            }
            return success;
        } catch (Exception e) {
            log.error("释放分布式锁失败 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 批量获取缓存
     * @param keys 键列表
     * @return 值列表
     */
    public List<Object> multiGet(List<String> keys) {
        try {
            return redisTemplate.opsForValue().multiGet(keys);
        } catch (Exception e) {
            log.error("批量获取缓存失败 - keys: {}", keys, e);
            return null;
        }
    }

    /**
     * 批量设置缓存
     * @param keyValueMap 键值对
     * @return 是否成功
     */
    public boolean multiSet(Map<String, Object> keyValueMap) {
        try {
            redisTemplate.opsForValue().multiSet(keyValueMap);
            return true;
        } catch (Exception e) {
            log.error("批量设置缓存失败 - map: {}", keyValueMap.keySet(), e);
            return false;
        }
    }


    /**
     * 模糊查询key
     * @param pattern 模式
     * @return key集合
     */
    public Set<String> keys(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) {
            log.warn("模糊查询模式不能为空");
            return Collections.emptySet();
        }
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && keys.size() > 1000) {
                log.warn("模糊查询返回过多key: {} 个，请优化查询条件", keys.size());
            }
            return keys != null ? keys : Collections.emptySet();
        } catch (Exception e) {
            log.error("模糊查询key失败 - pattern: {}", pattern, e);
            return Collections.emptySet();
        }
    }

    /**
     * 检查Redis连接状态
     * @return 是否连接正常
     */
    public boolean ping() {
        try {
            String result = redisTemplate.execute(RedisConnectionCommands::ping);
            return "PONG".equals(result);
        } catch (Exception e) {
            log.error("Redis连接检查失败", e);
            return false;
        }
    }
    
    /**
     * 获取Redis信息
     * @return Redis信息
     */
    public String getRedisInfo() {
        try {
            return redisTemplate.execute((RedisCallback<String>)connection -> {
                Properties info = connection.info();
                return info != null ? info.toString() : "";
            });
        } catch (Exception e) {
            log.error("获取Redis信息失败", e);
            return null;
        }
    }
    
    /**
     * 获取数据库大小
     * @return 数据库大小
     */
    public Long getDbSize() {
        try {
            return redisTemplate.execute(DefaultedRedisConnection::dbSize);
        } catch (Exception e) {
            log.error("获取数据库大小失败", e);
            return 0L;
        }
    }
    
    /**
     * 设置值当且仅当key不存在时
     * @param key 键
     * @param value 值
     * @return 是否设置成功
     */
    public boolean setIfAbsent(String key, Object value) {
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value));
        } catch (Exception e) {
            log.error("设置值失败 - key: {}", key, e);
            return false;
        }
    }
    
    /**
     * 设置值当且仅当key不存在时（带过期时间）
     * @param key 键
     * @param value 值
     * @param timeout 过期时间
     * @param unit 时间单位
     * @return 是否设置成功
     */
    public boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        if (StringUtils.isEmpty(key)) {
            log.warn("设置值失败：key不能为空");
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit));
        } catch (Exception e) {
            log.error("设置值失败 - key: {}", key, e);
            return false;
        }
    }

    /**
     * 递增操作（带过期时间）
     * @param key 键
     * @param delta 要增加的值
     * @param timeout 过期时间（秒）
     * @return 增加后的值
     */
    public long incrWithExpire(String key, long delta, long timeout) {
        if (StringUtils.isEmpty(key)) {
            throw new IllegalArgumentException("key不能为空");
        }
        if (delta < 0) {
            throw new RuntimeException("递增因子必须大于0");
        }
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            if (timeout > 0 && result != null && result == delta) {
                // 只有在新创建的key时才设置过期时间
                expire(key, timeout);
            }
            return result != null ? result : 0L;
        } catch (Exception e) {
            log.error("递增操作失败 - key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 批量删除缓存（按模式）
     * @param pattern 模式
     * @return 删除的数量
     */
    public long deleteByPattern(String pattern) {
        if (pattern == null || pattern.trim().isEmpty()) {
            log.warn("删除模式不能为空");
            return 0L;
        }
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (!keys.isEmpty()) {
                if (keys.size() > 1000) {
                    log.warn("批量删除数量过多: {} 个，请谨慎操作", keys.size());
                }
                Long deleted = redisTemplate.delete(keys);
                log.info("批量删除缓存 - pattern: {}, count: {} deleted:{}", pattern, keys.size(), deleted);
                return deleted;
            }
            return 0L;
        } catch (Exception e) {
            log.error("批量删除缓存失败 - pattern: {}", pattern, e);
            return 0L;
        }
    }


}