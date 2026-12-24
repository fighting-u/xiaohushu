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
     * 小狐书全局 ID 生成器 KEY
     */
    public static final String XIAOHUSHU_ID_GENERATOR_KEY = "xiaohushu_id_generator";

    /**
     * 用户角色数据 KEY 前缀
     */
    private static final String USER_ROLES_KEY_PREFIX = "user:roles:";

    /**
     * 角色对应的权限集合 KEY 前缀
     */
    private static final String ROLE_PERMISSIONS_KEY_PREFIX = "role:permissions:";

    /**
     * 角色权限同步标记 KEY（分布式锁标识，防止集群部署重复同步）
     */
    public static final String PUSH_PERMISSION_FLAG = "push_permission_flag";

    /**
     * 构建登录校验使用的验证码key。
     *
     * @param phone 手机号
     * @return 验证码key
     */
    public static String buildVerificationCodeKey(String phone) {
        return VERIFICATION_CODE_KEY_PREFIX + phone;
    }

    /**
     * 构建同一手机号的发送频率限制key。
     *
     * @param phone 手机号
     * @return 发送限频key
     */
    public static String buildVerificationCodeLimitKey(String phone) {
        return VERIFICATION_CODE_LIMIT_KEY_PREFIX + phone;
    }

    /**
     * 构建用户角色缓存 Key。
     *
     * @param userId 用户 ID
     * @return 用户角色缓存 Key
     */
    public static String buildUserRoleKey(Long userId) {
        return USER_ROLES_KEY_PREFIX + userId;
    }

    /**
     * 构建角色对应的权限集合缓存 Key。
     *
     * @param roleKey 角色唯一标识
     * @return 角色权限集合缓存 Key
     */
    public static String buildRolePermissionsKey(String roleKey) {
        return ROLE_PERMISSIONS_KEY_PREFIX + roleKey;
    }
}
