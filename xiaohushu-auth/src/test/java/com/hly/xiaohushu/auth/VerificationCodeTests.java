package com.hly.xiaohushu.auth;

import com.hly.xiaohushu.auth.controller.VerificationCodeController;
import com.hly.xiaohushu.auth.exception.GlobalExceptionHandler;
import com.hly.xiaohushu.auth.service.impl.VerificationCodeServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 验证短信接口的参数校验、限频与验证码缓存行为。
 **/
class VerificationCodeTests {

    private static final String URL = "/verification/code/send";
    private final RedisTemplate<String, Object> redis = Mockito.mock();
    private final ValueOperations<String, Object> values = Mockito.mock();
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(
                    new VerificationCodeController(new VerificationCodeServiceImpl(redis)))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    /**
     * 非法手机号应在访问 Redis 前被拒绝。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void rejectsInvalidPhone() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"phone\":\"123\"}"))
                .andExpect(jsonPath("$.errorCode").value("AUTH-10001"));
        verifyNoInteractions(redis);
    }

    /**
     * 模拟首次发送、限频拦截和限频到期后的重发。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void resendsAfterCooldown() throws Exception {
        String body = "{\"phone\":\"13800000000\"}";
        String codeKey = "verification_code:13800000000";
        when(redis.opsForValue()).thenReturn(values);
        when(values.setIfAbsent("verification_code_limit:13800000000", 1, 60, TimeUnit.SECONDS))
                .thenReturn(true, false, true);

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").doesNotExist());
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.errorCode").value("AUTH-20000"));
        // 被拦截的请求不能覆盖原验证码。
        verify(values).set(eq(codeKey), matches("[0-9]{6}"), eq(5L), eq(TimeUnit.MINUTES));

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.success").value(true));
        verify(values, times(2)).set(eq(codeKey), matches("[0-9]{6}"), eq(5L), eq(TimeUnit.MINUTES));
    }
}
