package com.hly.xiaohushu.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 网关服务的 RedisTemplate 序列化配置
 **/
@Configuration
public class RedisTemplateConfig {

    /**
     * 创建使用字符串键和 JSON 值的 Redis 操作模板，与认证服务序列化方式保持一致。
     *
     * @param connectionFactory Spring Boot 自动配置的 Redis 连接工厂
     * @return 网关服务使用的 Redis 操作模板
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);

        // Redis 键和 Hash 字段名均以可读字符串存储
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        redisTemplate.setKeySerializer(keySerializer);
        redisTemplate.setHashKeySerializer(keySerializer);

        // 普通值和 Hash 字段值统一使用 JSON 格式
        Jackson2JsonRedisSerializer<Object> valueSerializer = new Jackson2JsonRedisSerializer<>(Object.class);
        redisTemplate.setValueSerializer(valueSerializer);
        redisTemplate.setHashValueSerializer(valueSerializer);

        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }
}
