package com.jwjang.product.infrastructure.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

@Configuration
public class RedisCacheConfig {

    private CacheManager cacheManagerInstance;

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();

        RedisCacheConfiguration cacheConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(10))
            .serializeKeysWith(
                RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer))
            .disableCachingNullValues();

        RedisCacheManager manager = RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(cacheConfig)
            .build();
        this.cacheManagerInstance = manager;
        return manager;
    }

    /** 서비스 재시작 시 PageImpl 역직렬화 오류 방지를 위해 캐시 초기화 */
    @EventListener(ApplicationReadyEvent.class)
    public void clearCacheOnStartup() {
        try {
            if (cacheManagerInstance != null) {
                cacheManagerInstance.getCacheNames()
                    .forEach(name -> {
                        var cache = cacheManagerInstance.getCache(name);
                        if (cache != null) cache.clear();
                    });
            }
        } catch (Exception ignored) {}
    }
}
