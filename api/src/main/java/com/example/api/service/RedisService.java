package com.example.api.service;

import java.time.Duration;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.example.api.dto.JobCache;

import tools.jackson.databind.ObjectMapper;

@Service
public class RedisService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisService(RedisTemplate<String, String> redisTemplate,
                        ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void set(String key, JobCache jobCache) {
        Duration ttl = Duration.ofMinutes(2);
        String value = objectMapper.writeValueAsString(jobCache);
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    public JobCache get(String key) {
        String value = redisTemplate.opsForValue().get(key);

        if (value == null){
            return null;
        }

        return objectMapper.readValue(value, JobCache.class);
    }
}
