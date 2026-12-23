package com.hly.xiaohushu.auth.service.impl;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import com.hly.xiaohushu.auth.model.vo.verificationcode.SendVerificationCodeReqVO;
import com.hly.xiaohushu.auth.service.VerificationCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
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

    private static final int SEND_INTERVAL_SECONDS = 60;
    private static final int CODE_TTL_MINUTES = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取发送资格后生成六位数字验证码，重发时刷新有效期。
     *
     * @param request 发送请求
     * @return 不包含验证码的成功响应
     * @throws BizException 同一手机号仍处于限频期时抛出
     */
    @Override
    public Response<Void> send(SendVerificationCodeReqVO request) {
        String phone = request.getPhone();
        String limitKey = RedisKeyConstants.buildVerificationCodeLimitKey(phone);

        // 原子地创建限频键并设置过期时间，避免并发请求重复发送。
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(limitKey, 1, SEND_INTERVAL_SECONDS, TimeUnit.SECONDS);
        if (!Boolean.TRUE.equals(acquired)) {
            throw new BizException(ResponseCodeEnum.VERIFICATION_CODE_SEND_FREQUENTLY);
        }

        // 保留前导零，确保验证码始终为六位。
        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));

        // TODO 接入短信服务。明确发送失败时释放本次限频并返回失败，保留原验证码。
        // 暂按发送成功处理，覆盖旧验证码并重新计时。
        String codeKey = RedisKeyConstants.buildVerificationCodeKey(phone);
        redisTemplate.opsForValue().set(codeKey, code, CODE_TTL_MINUTES, TimeUnit.MINUTES);
        return Response.success();
    }
}
