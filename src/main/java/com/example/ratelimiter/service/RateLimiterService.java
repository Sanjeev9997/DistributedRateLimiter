package com.example.ratelimiter.service;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.Builder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RateLimiterService {

    private final int capacity;
    private final int refillPerSec;
    private final MeterRegistry registry;
    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> script;

    public  RateLimiterService(StringRedisTemplate redis, @Value("${ratelimit.capacity}") int capacity, @Value("${ratelimit.refill-per-sec}") int refillPerSEc,MeterRegistry registry) {
        this.redis=redis;
        this.script=new DefaultRedisScript<>();
        this.script.setLocation(new ClassPathResource("token_bucket.lua"));
        this.script.setResultType(Long.class);
        this.capacity=capacity;
        this.refillPerSec=refillPerSEc;
        this.registry=registry;
    }

    public Boolean isAllowed(String clientId){
        try {
            Long result = redis.execute(script,
                    List.of("rate" + clientId),
                    String.valueOf(capacity),
                    String.valueOf(refillPerSec)
            );
            boolean allowed=result != null && result == 1L;
            registry.counter("ratelimit.requests","result",allowed?"allowed":"blocked").increment();
            return allowed;
        } catch (DataAccessException e){
            System.err.println("Redis unavailable: "+ e.getMessage());
            registry.counter("ratelimit.requests","result","fail_open").increment();
            return true;
        }
    }

}
