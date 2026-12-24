package com.hly.framework.redis.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: Redis 公共自动配置类，统一微服务间 RedisTemplate 的 Key/Value 序列化方式
 **/
@AutoConfiguration(before = RedisAutoConfiguration.class)
@ConditionalOnClass(RedisOperations.class)
public class RedisTemplateAutoConfiguration {

    /**
     * 创建使用字符串键和 JSON 值的 Redis 操作模板。
     * 在 Spring Boot 默认 RedisAutoConfiguration 之前生效，确保各微服务统一序列化策略；
     * 若业务服务自行定义了名为 redisTemplate 的 Bean，则当前自动配置自动退让。
     *
     * @param connectionFactory Spring Boot 自动配置的 Redis 连接工厂
     * @return 统一序列化的 Redis 操作模板
     */
    @Bean
    @ConditionalOnMissingBean(name = "redisTemplate")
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
