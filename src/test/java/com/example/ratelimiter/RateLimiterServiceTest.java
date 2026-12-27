package com.example.ratelimiter;

import com.example.ratelimiter.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.testcontainers.containers.GenericContainer;

import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "ratelimit.capacity=5",
        "ratelimit.refill-per-sec=1",
        "spring.data.redis.timeout=5s"
})
public class RateLimiterServiceTest {

    @TestConfiguration
    static class RedisConfig{
        @Bean
        @ServiceConnection(name = "redis")
        GenericContainer<?> redis(){
            return new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);
        }
    }
    @Autowired
    RateLimiterService rateLimiterService;

    @Test
    void blockRequestsOverCapacity(){
        String client= UUID.randomUUID().toString();
        long allowed= IntStream.range(0,20).parallel().filter(i->rateLimiterService.isAllowed(client)).count();
        assertTrue(allowed>=5 && allowed<=6, "allowed: "+allowed);
    }
}
