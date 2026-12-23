package com.hly.xiaohushu.auth.service.impl;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import com.hly.xiaohushu.auth.model.vo.verificationcode.SendVerificationCodeReqVO;
import com.hly.xiaohushu.auth.service.VerificationCodeService;
import com.hly.xiaohushu.auth.sms.AliyunSmsHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 按手机号限制短信发送频率并缓存最新验证码。
 **/
@Service
@RequiredArgsConstructor
public class VerificationCodeServiceImpl implements VerificationCodeService {

    // Redis 短信验证码发送冷却时间，单位为秒。
    private static final int SEND_INTERVAL_SECONDS = 60;
    // Redis 短信验证码有效期，单位为分钟。
    private static final int CODE_TTL_MINUTES = 5;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RedisTemplate<String, Object> redisTemplate;

    private final AliyunSmsHelper aliyunSmsHelper;

    @Qualifier("taskExecutor")
    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * 异步发送短信并缓存验证码。
     *
     * @param request 发送请求
     * @return 短信任务提交结果
     * @throws BizException 请求过于频繁时抛出
     */
    @Override
    public Response<Void> send(SendVerificationCodeReqVO request) {
        String phone = request.getPhone();

        // 同一手机号每 60 秒只能申请一次验证码。
        String limitKey = RedisKeyConstants.buildVerificationCodeLimitKey(phone);
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(limitKey, 1, SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(acquired)) {
            throw new BizException(ResponseCodeEnum.VERIFICATION_CODE_SEND_FREQUENTLY);
        }

        // 生成六位验证码，供短信发送和 Redis 缓存共用。
        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));

        // todo: 协程更合适吧
        threadPoolTaskExecutor.execute(() -> {
            String templateParam = "{\"code\":\"%s\",\"min\":\"%d\"}".formatted(code, CODE_TTL_MINUTES);
            aliyunSmsHelper.sendMessage(phone, templateParam);
        });

        // 新验证码覆盖旧值，重新计时 5 分钟。
        String codeKey = RedisKeyConstants.buildVerificationCodeKey(phone);
        redisTemplate.opsForValue().set(codeKey, code, CODE_TTL_MINUTES, TimeUnit.MINUTES);
        return Response.success();
    }
}
