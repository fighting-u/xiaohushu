package com.hly.xiaohushu.auth;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponseBody;
import com.hly.framework.redis.config.RedisTemplateAutoConfiguration;
import com.hly.xiaohushu.auth.config.ThreadPoolConfig;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.model.vo.verificationcode.SendVerificationCodeReqVO;
import com.hly.xiaohushu.auth.service.impl.VerificationCodeServiceImpl;
import com.hly.xiaohushu.auth.sms.AliyunAccessKeyProperties;
import com.hly.xiaohushu.auth.sms.AliyunSmsClientConfig;
import com.hly.xiaohushu.auth.sms.AliyunSmsHelper;
import com.hly.xiaohushu.auth.sms.AliyunSmsProperties;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 使用真实 Redis 和模拟短信客户端验证验证码写入与限频。
 **/
@SpringBootTest(classes = {RedisTemplateAutoConfiguration.class, RedisAutoConfiguration.class, ThreadPoolConfig.class,
        AliyunAccessKeyProperties.class, AliyunSmsProperties.class, AliyunSmsClientConfig.class,
        AliyunSmsHelper.class, VerificationCodeServiceImpl.class}, properties = {
        "ALIBABA_CLOUD_ACCESS_KEY_ID=test", "ALIBABA_CLOUD_ACCESS_KEY_SECRET=test"
})
class VerificationCodeRedisTests {

    @Resource
    private RedisTemplate<String, Object> redis;

    @Resource
    private AliyunSmsProperties properties;

    @Resource
    private VerificationCodeServiceImpl service;

    @MockitoBean
    private Client smsClient;

    // 增加同类型线程池，验证构造器按名称选择 taskExecutor。
    @MockitoBean(name = "otherExecutor")
    private ThreadPoolTaskExecutor otherExecutor;

    /**
     * 验证两个 Redis 键的有效期和实际线程池发送的模板参数。
     *
     * @throws Exception 初始化配置或调用模拟客户端失败时抛出
     */
    @Test
    void sendsAndCachesCode() throws Exception {
        String phone = "test:" + UUID.randomUUID();
        String limit = RedisKeyConstants.buildVerificationCodeLimitKey(phone);
        String code = RedisKeyConstants.buildVerificationCodeKey(phone);
        var request = new SendVerificationCodeReqVO();
        request.setPhone(phone);
        try {
            when(smsClient.sendSmsVerifyCodeWithOptions(any(), any())).thenReturn(new SendSmsVerifyCodeResponse()
                    .setBody(new SendSmsVerifyCodeResponseBody().setSuccess(true).setCode("OK")));

            service.send(request);
            verify(otherExecutor, never()).execute(any(Runnable.class));
            var saved = (String) redis.opsForValue().get(code);
            assertThat(saved).matches("[0-9]{6}");
            assertThat(redis.getExpire(code)).isBetween(290L, 300L);
            assertThat(redis.getExpire(limit)).isBetween(50L, 60L);
            verify(smsClient, timeout(5000)).sendSmsVerifyCodeWithOptions(argThat((SendSmsVerifyCodeRequest sms) ->
                    properties.getSignName().equals(sms.getSignName())
                            && properties.getTemplateCode().equals(sms.getTemplateCode())
                            && sms.getTemplateParam().equals("{\"code\":\"" + saved + "\",\"min\":\"5\"}")), any());
        } finally {
            redis.delete(List.of(limit, code));
        }
    }
}
