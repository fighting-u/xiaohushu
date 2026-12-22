package com.hly.framework.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 将 Java 对象序列化为 JSON，日期时间使用 ISO 8601 格式。
 **/
public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);

    /**
     * 禁止实例化工具类。
     */
    private JsonUtils() {
    }

    /**
     * 将对象转换为 JSON 字符串。
     *
     * @param obj 待序列化的对象
     * @return JSON 字符串
     * @throws IllegalArgumentException 对象无法序列化时抛出
     */
    public static String toJsonString(Object obj) {
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("JSON 序列化失败", ex);
        }
    }
}
