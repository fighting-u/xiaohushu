package com.hly.xiaohushu.auth;

import com.hly.xiaohushu.auth.controller.VerificationCodeController;
import com.hly.framework.web.exception.GlobalExceptionHandler;
import com.hly.xiaohushu.auth.service.impl.VerificationCodeServiceImpl;
import com.hly.xiaohushu.auth.sms.AliyunSmsHelper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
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
    private static final String BODY = "{\"phone\":\"13800000000\"}";
    private static final String LIMIT = "verification_code_limit:13800000000";
    private static final String CODE = "verification_code:13800000000";
    private final AliyunSmsHelper helper = Mockito.mock();
    private final ThreadPoolTaskExecutor executor = Mockito.mock();
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(
                    new VerificationCodeController(new VerificationCodeServiceImpl(redis, helper, executor)))
            .setControllerAdvice(new GlobalExceptionHandler("AUTH"))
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
     * 校验异步发送的验证码与缓存一致，并限制重复申请。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void sendsAndCachesCode() throws Exception {
        when(redis.opsForValue()).thenReturn(values);
        when(values.setIfAbsent(LIMIT, 1, 60, TimeUnit.SECONDS)).thenReturn(true, false, true);

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").doesNotExist());
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(jsonPath("$.errorCode").value("AUTH-20000"));

        // 短信任务尚未执行时，接口已返回且验证码已缓存。
        verifyNoInteractions(helper);
        var code = ArgumentCaptor.forClass(String.class);
        verify(values).set(eq(CODE), code.capture(), eq(5L), eq(TimeUnit.MINUTES));
        assertThat(code.getValue()).matches("[0-9]{6}");
        var task = ArgumentCaptor.forClass(Runnable.class);
        verify(executor).execute(task.capture());
        task.getValue().run();

        verify(helper).sendMessage("13800000000", "{\"code\":\"" + code.getValue() + "\",\"min\":\"5\"}");

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(jsonPath("$.success").value(true));
        verify(executor, times(2)).execute(any(Runnable.class));
    }
}
