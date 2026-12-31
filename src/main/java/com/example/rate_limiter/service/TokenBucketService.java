package com.example.rate_limiter.service;

import com.example.rate_limiter.config.RateLimitConfig;
import com.example.rate_limiter.model.RateLimitResult;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TokenBucketService {
    private final StringRedisTemplate stringRedisTemplate;
    private final RateLimitConfig rateLimitConfig;
    private final DefaultRedisScript<List>  redisScript;

    public TokenBucketService(StringRedisTemplate stringRedisTemplate, RateLimitConfig rateLimitConfig) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.rateLimitConfig = rateLimitConfig;

        this.redisScript = new DefaultRedisScript<>();
        this.redisScript.setLocation(new ClassPathResource("scripts/token_bucket.lua"));
        this.redisScript.setResultType(List.class);
    }

    public RateLimitResult tryConsume(String clientId){
        var client = rateLimitConfig.getClients().get(clientId);

        if(client == null){
            throw new IllegalArgumentException("Unknown client id: " + clientId);
        }

        String key="rate-limit:" + clientId;

        List<?> result=stringRedisTemplate.execute(
                redisScript,
                List.of(key),
                String.valueOf(client.capacity()),
                String.valueOf(client.refillRate())
        );

        if(result==null || result.size()!=3){
            throw new IllegalArgumentException("Invalid Redis response.");
        }

        return new RateLimitResult(
                ((Number) result.get(0)).longValue()==1,
                ((Number) result.get(1)).longValue(),
                ((Number) result.get(2)).longValue()
        );
    }
}
