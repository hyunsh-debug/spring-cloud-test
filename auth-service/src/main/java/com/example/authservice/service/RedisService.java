package com.example.authservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


public interface RedisService {
    boolean set(String key, Object value);
    boolean setAndTtl(String key, Object value, long time);
    boolean expire(String key);
    boolean expire(String key, long time);
    long getExpire(String key);
    Object get(String key);
    Object getAndRefreshTtl(String key, long time);
    boolean delete(String key);
}
