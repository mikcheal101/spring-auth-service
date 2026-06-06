package com.mikkytrionze.auth.application.config;

import com.mikkytrionze.auth.application.services.TokenBlacklistService;
import com.mikkytrionze.auth.application.services.impl.NoopTokenBlacklistService;
import com.mikkytrionze.auth.application.services.impl.RedisTokenBlacklistService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class TokenBlacklistConfig {

    @Bean
    @ConditionalOnBean(StringRedisTemplate.class)
    public TokenBlacklistService redisTokenBlacklistService(StringRedisTemplate redisTemplate) {
        return new RedisTokenBlacklistService(redisTemplate);
    }

    @Bean
    @ConditionalOnMissingBean(TokenBlacklistService.class)
    public TokenBlacklistService noopTokenBlacklistService() {
        return new NoopTokenBlacklistService();
    }
}
