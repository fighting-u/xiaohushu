package com.hly.xiaohushu.auth;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 验证认证服务通过 RedisTemplate 操作 Redis 字符串键值
 **/
@SpringBootTest
class RedisTests {

    // 每个用例使用独立的键，避免覆盖已有的 name 或依赖执行顺序。
    private final String key = "xiaohushu:auth:test:name:" + UUID.randomUUID();

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 清理当前用例写入的数据，即使断言失败也执行。
     */
    @AfterEach
    void cleanUp() {
        redisTemplate.delete(key);
    }

    /**
     * 写入键值并验证写入结果。
     */
    @Test
    void testSetKeyValue() {
        redisTemplate.opsForValue().set(key, "hly");
        assertThat(redisTemplate.opsForValue().get(key)).isEqualTo("hly");
    }

    /**
     * 验证写入前后键的存在状态。
     */
    @Test
    void testHasKey() {
        assertThat(redisTemplate.hasKey(key)).isFalse();
        redisTemplate.opsForValue().set(key, "hly");
        assertThat(redisTemplate.hasKey(key)).isTrue();
    }

    /**
     * 验证读取不存在的键返回空值，写入后可读回原始字符串。
     */
    @Test
    void testGetValue() {
        assertThat(redisTemplate.opsForValue().get(key)).isNull();
        redisTemplate.opsForValue().set(key, "hly");
        assertThat(redisTemplate.opsForValue().get(key)).isEqualTo("hly");
    }

    /**
     * 删除已存在的键并确认该键已不存在。
     */
    @Test
    void testDelete() {
        redisTemplate.opsForValue().set(key, "hly");
        assertThat(redisTemplate.delete(key)).isTrue();
        assertThat(redisTemplate.hasKey(key)).isFalse();
    }
}
