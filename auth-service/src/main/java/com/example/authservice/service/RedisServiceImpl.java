package com.example.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {
    @Value("${spring.redis.ttl:60}")
    private int timeToLive;
    private final RedisTemplate redisTemplate;

    @Override
    public boolean set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value, timeToLive, TimeUnit.MINUTES);
            return true;
        } catch (Exception e) {
            log.error("Redis set error: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean setAndTtl(String key, Object value, long minutes) {
        try {
            redisTemplate.opsForValue().set(key, value, minutes, TimeUnit.MINUTES);
            return true;
        } catch (Exception e) {
            log.error("Redis setAndTtl error: {}", e.getMessage(), e);
            return false;
        }
    }
    @Override
    public boolean expire(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, timeToLive, TimeUnit.MINUTES));
        } catch (Exception e) {
            log.error("Redis expire error: {}", e.getMessage(), e);
            return false;
        }
    }
    @Override
    public boolean expire(String key, long minutes) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, minutes, TimeUnit.MINUTES));
        } catch (Exception e) {
            log.error("Redis expire error: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public long getExpire(String key) {
        try {
            Long ttl = redisTemplate.getExpire(key, TimeUnit.MINUTES);
            return ttl == null ? -2 : ttl; // -2: no key, -1: no expire
        } catch (Exception e) {
            log.error("Redis getExpire error: {}", e.getMessage(), e);
            return -2;
        }
    }

    @Override
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get error: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public Object getAndRefreshTtl(String key, long minutes) {
        Object v = get(key);
        if (v != null) expire(key, minutes);
        return v;
    }

    @Override
    public boolean delete(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.delete(key));
        } catch (Exception e) {
            log.error("Redis delete error: {}", e.getMessage(), e);
            return false;
        }
    }
}
