package com.hly.xiaohushu.gateway.auth;

import cn.dev33.satoken.stp.StpInterface;
import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.hly.xiaohushu.gateway.constant.RedisKeyConstants;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: Sa-Token 自定义权限验证接口扩展，从 Redis 查询当前登录用户的角色与权限集合
 **/
@Component
@Slf4j
public class StpInterfaceImpl implements StpInterface {

    /**
     * Redis 操作模板，用于读取用户角色与角色权限缓存
     */
    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /**
     * Jackson 序列化器，用于反序列化 Redis 中的角色与权限 JSON 集合
     */
    @Resource
    private ObjectMapper objectMapper;

    /**
     * 查询指定登录账号拥有的权限标识集合。
     * 先根据用户 ID 获取其角色列表，再通过 multiGet 批量查询各角色对应的权限集合。
     *
     * @param loginId   登录用户 ID（即 StpUtil.login() 传入的标识）
     * @param loginType 账号体系类型
     * @return 权限标识集合
     */
    @SneakyThrows
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        log.info("## 获取用户权限列表, loginId: {}", loginId);

        // 构建 用户-角色 Redis Key 并查询当前用户的角色列表
        String userRolesKey = RedisKeyConstants.buildUserRoleKey(Long.valueOf(loginId.toString()));
        String userRolesValue = redisTemplate.opsForValue().get(userRolesKey);

        if (StringUtils.isBlank(userRolesValue)) {
            return Collections.emptyList();
        }

        // 将角色 JSON 字符串反序列化为角色标识列表
        List<String> userRoleKeys = objectMapper.readValue(userRolesValue, new TypeReference<>() {});

        if (CollUtil.isNotEmpty(userRoleKeys)) {
            // 构建 角色-权限 Redis Key 集合
            List<String> rolePermissionsKeys = userRoleKeys.stream()
                    .map(RedisKeyConstants::buildRolePermissionsKey)
                    .toList();

            // 批量查询各角色对应的权限集合，减少 Redis 网络 IO 次数
            List<String> rolePermissionsValues = redisTemplate.opsForValue().multiGet(rolePermissionsKeys);

            if (CollUtil.isNotEmpty(rolePermissionsValues)) {
                List<String> permissions = Lists.newArrayList();

                // 遍历所有角色的权限 JSON 集合并合并结果
                rolePermissionsValues.forEach(jsonValue -> {
                    if (StringUtils.isBlank(jsonValue)) {
                        return;
                    }
                    try {
                        List<String> rolePermissions = objectMapper.readValue(jsonValue, new TypeReference<>() {});
                        permissions.addAll(rolePermissions);
                    } catch (JsonProcessingException e) {
                        log.error("==> JSON 解析错误: ", e);
                    }
                });

                return permissions;
            }
        }

        return Collections.emptyList();
    }

    /**
     * 查询指定登录账号拥有的角色标识集合。
     *
     * @param loginId   登录用户 ID（即 StpUtil.login() 传入的标识）
     * @param loginType 账号体系类型
     * @return 角色标识集合
     */
    @SneakyThrows
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        log.info("## 获取用户角色列表, loginId: {}", loginId);

        // 构建 用户-角色 Redis Key 并查询该用户的角色集合
        String userRolesKey = RedisKeyConstants.buildUserRoleKey(Long.valueOf(loginId.toString()));
        String userRolesValue = redisTemplate.opsForValue().get(userRolesKey);

        if (StringUtils.isBlank(userRolesValue)) {
            return Collections.emptyList();
        }

        // 将角色 JSON 字符串反序列化为 List<String>
        return objectMapper.readValue(userRolesValue, new TypeReference<>() {});
    }
}
