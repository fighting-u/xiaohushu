package com.hly.xiaohushu.gateway.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 网关服务鉴权相关的 Redis Key 全局常量类
 **/
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RedisKeyConstants {

    /**
     * 用户对应角色集合 KEY 前缀
     */
    private static final String USER_ROLES_KEY_PREFIX = "user:roles:";

    /**
     * 角色对应的权限集合 KEY 前缀
     */
    private static final String ROLE_PERMISSIONS_KEY_PREFIX = "role:permissions:";

    /**
     * 构建用户对应的角色集合缓存 Key。
     *
     * @param userId 用户 ID
     * @return 用户角色集合缓存 Key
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
