package com.example.web.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.concurrent.TimeUnit;

/**
 * RedisService 类提供了简化的 Redis 操作接口，用于在 Spring Boot 应用中存储和检索数据。
 * 它通过 RedisTemplate 与 Redis 服务器交互，执行常见的操作如设置值、获取值、设置值带过期时间和删除值。
 */
@Service
public class RedisService {
/*
   意义: RedisTemplate 是 Spring 提供的一个 Redis 操作模板，它抽象了 Redis 的底层访问，
   使开发者可以用 Java 对象操作 Redis。使用 @Autowired 注解，Spring 自动将配置好的 RedisTemplate 注入到 RedisService 类中
*/
    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    //向redis中存储一个键
    public void setValue(String key,Object value){
        redisTemplate.opsForValue().set(key,value);
    }

    //通过key获取对应的value
    public Object getValue(String key){
        return redisTemplate.opsForValue().get(key);

    }
    //delete:通过key值删除对应的值
    public void  deleteValue(@RequestParam String key) {
            redisTemplate.delete(key);
    }
    //作用：从redis中存储一个键值对，并设置过期时间
    //timeout:指定时间量，timeUnit指定时间单位
    public void setValueWithExpireTime(@RequestParam String key, Object value,
                                       Long time, TimeUnit timeUnit) {
        redisTemplate.opsForValue().set(key,value,time,timeUnit);
    }
    // 2. 批量删除（支持模糊匹配，如删除appuser:id:*）
    public void deleteKeys(String pattern) {
        redisTemplate.delete(redisTemplate.keys(pattern));
    }
    // 新增3参数方法：支持过期时间（核心修复）
    public void setValue(String key, Object value, long expireSeconds) {
        redisTemplate.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
    }
    // 3. 提供RedisTemplate直接操作（用于复杂操作）
    public RedisTemplate<String, Object> getRedisTemplate() {
        return redisTemplate;
    }

}
