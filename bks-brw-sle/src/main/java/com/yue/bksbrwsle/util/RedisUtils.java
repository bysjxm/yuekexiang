package com.yue.bksbrwsle.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis工具类：用于JWT黑名单管理、通用缓存操作
 */
@Component
public class RedisUtils {

    // Redis键前缀
    private static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 将Token加入黑名单
     */
    public void addBlacklist(String token, long expireSeconds) {
        if (expireSeconds <= 0) {
            return;
        }
        String key = JWT_BLACKLIST_PREFIX + token;
        stringRedisTemplate.opsForValue().set(key, "", expireSeconds, TimeUnit.SECONDS);
    }

    /**
     * 检查Token是否在黑名单中
     */
    public boolean isInBlacklist(String token) {
        String key = JWT_BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    /**
     * 从黑名单移除Token
     */
    public void removeFromBlacklist(String token) {
        String key = JWT_BLACKLIST_PREFIX + token;
        stringRedisTemplate.delete(key);
    }
}