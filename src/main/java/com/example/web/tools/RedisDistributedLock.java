package com.example.web.tools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁工具类
 * 解决并发场景下的资源竞争问题（如重复创建相同编码的库位）
 */
@Component
public class RedisDistributedLock {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 释放锁的Lua脚本（确保判断和删除的原子性）
    private static final String UNLOCK_SCRIPT = "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end";

    /**
     * 获取分布式锁
     * @param lockKey 锁的键（需唯一标识资源）
     * @param requestId 唯一标识（如UUID，用于防止误释放其他线程的锁）
     * @param expireTime 锁的过期时间（防止死锁）
     * @param timeUnit 时间单位
     * @return 是否获取成功
     */
    public boolean tryLock(String lockKey, String requestId, long expireTime, TimeUnit timeUnit) {
        // 使用SET NX命令：不存在则设置，同时设置过期时间（原子操作）
        Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, requestId, expireTime, timeUnit);
        return Boolean.TRUE.equals(result); // 处理自动拆箱可能的null问题
    }

    /**
     * 释放分布式锁
     * @param lockKey 锁的键
     * @param requestId 加锁时的唯一标识
     * @return 是否释放成功
     */
    public boolean unlock(String lockKey, String requestId) {
        // 执行Lua脚本：只有当锁的value等于requestId时才释放（确保原子性）
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(UNLOCK_SCRIPT, Long.class);
        Long result = redisTemplate.execute(redisScript, Collections.singletonList(lockKey), requestId);
        return result != null && result > 0;
    }
}