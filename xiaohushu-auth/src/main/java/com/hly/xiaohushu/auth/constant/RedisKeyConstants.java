package com.hly.xiaohushu.auth.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 统一构建认证服务的 Redis 键。
 **/
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RedisKeyConstants {

    /**
     * 验证码 KEY 前缀
     */
    private static final String VERIFICATION_CODE_KEY_PREFIX = "verification_code:";

    /**
     * 验证码发送频率限制 KEY 前缀
     */
    private static final String VERIFICATION_CODE_LIMIT_KEY_PREFIX = "verification_code_limit:";

    /**
     * 构建登录校验使用的验证码 key。
     *
     * @param phone 手机号
     * @return 验证码 key
     */
    public static String buildVerificationCodeKey(String phone) {
        return VERIFICATION_CODE_KEY_PREFIX + phone;
    }

    /**
     * 构建同一手机号的发送频率限制 key。
     *
     * @param phone 手机号
     * @return 发送限频 key
     */
    public static String buildVerificationCodeLimitKey(String phone) {
        return VERIFICATION_CODE_LIMIT_KEY_PREFIX + phone;
    }
}
