package com.hly.xiaohushu.auth.runner;

import com.hly.framework.common.util.JsonUtils;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.domain.dataobject.PermissionDO;
import com.hly.xiaohushu.auth.domain.dataobject.RoleDO;
import com.hly.xiaohushu.auth.domain.dataobject.RolePermissionDO;
import com.hly.xiaohushu.auth.domain.mapper.PermissionDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.RoleDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.RolePermissionDOMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 验证服务启动时同步角色-权限集合到 Redis 的逻辑与分布式锁防重机制。
 **/
@ExtendWith(MockitoExtension.class)
class PushRolePermissions2RedisRunnerTests {

    /**
     * 模拟 Redis 操作模板
     */
    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 模拟 Redis 字符串值操作对象
     */
    @Mock
    private ValueOperations<String, Object> valueOperations;

    /**
     * 模拟角色表 Mapper
     */
    @Mock
    private RoleDOMapper roleDOMapper;

    /**
     * 模拟权限表 Mapper
     */
    @Mock
    private PermissionDOMapper permissionDOMapper;

    /**
     * 模拟角色权限关联表 Mapper
     */
    @Mock
    private RolePermissionDOMapper rolePermissionDOMapper;

    /**
     * 待测启动同步器实例
     */
    private PushRolePermissions2RedisRunner runner;

    /**
     * 每个测试方法前初始化待测实例和公共 Stub。
     */
    @BeforeEach
    void setUp() {
        runner = new PushRolePermissions2RedisRunner(
                redisTemplate,
                roleDOMapper,
                permissionDOMapper,
                rolePermissionDOMapper
        );
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    /**
     * 验证获取同步锁成功后，能正确查询、过滤并同步角色对应的 APP 端启用权限至 Redis。
     */
    @Test
    void pushesEnabledRolePermissionsWhenLockAcquired() {
        // 模拟成功获取分布式同步锁
        when(valueOperations.setIfAbsent(RedisKeyConstants.PUSH_PERMISSION_FLAG, "1", 1, TimeUnit.DAYS))
                .thenReturn(true);

        // 模拟已启用的普通用户角色
        RoleDO commonRole = RoleDO.builder()
                .id(1L)
                .roleKey("common_user")
                .roleName("普通用户")
                .build();
        when(roleDOMapper.selectEnabledList()).thenReturn(List.of(commonRole));

        // 模拟角色关联了 3 个权限，其中权限 3 未在 APP 启用权限列表中（应被过滤）
        when(rolePermissionDOMapper.selectByRoleIds(List.of(1L))).thenReturn(List.of(
                RolePermissionDO.builder().roleId(1L).permissionId(1L).build(),
                RolePermissionDO.builder().roleId(1L).permissionId(2L).build(),
                RolePermissionDO.builder().roleId(1L).permissionId(3L).build()
        ));

        PermissionDO publishNote = PermissionDO.builder()
                .id(1L)
                .name("发布笔记")
                .permissionKey("app:note:publish")
                .build();
        PermissionDO publishComment = PermissionDO.builder()
                .id(2L)
                .name("发布评论")
                .permissionKey("app:comment:publish")
                .build();
        when(permissionDOMapper.selectAppEnabledList()).thenReturn(List.of(publishNote, publishComment));

        // 执行启动同步任务
        runner.run(new DefaultApplicationArguments());

        // 校验写入 Redis 的 Key（按角色标识）和 JSON 内容（权限标识集合）正确且过滤了未启用权限
        String expectedKey = RedisKeyConstants.buildRolePermissionsKey("common_user");
        String expectedJson = JsonUtils.toJsonString(List.of("app:note:publish", "app:comment:publish"));
        verify(valueOperations).set(eq(expectedKey), eq(expectedJson));
    }

    /**
     * 验证同步标记已存在（加锁失败）时，直接跳过数据库查询和 Redis 写入。
     */
    @Test
    void skipsSyncWhenAlreadyPushed() {
        // 模拟加锁失败（其他节点已完成同步）
        when(valueOperations.setIfAbsent(RedisKeyConstants.PUSH_PERMISSION_FLAG, "1", 1, TimeUnit.DAYS))
                .thenReturn(false);

        runner.run(new DefaultApplicationArguments());

        // 确认未触发任何 Mapper 查询和权限写入操作
        verifyNoInteractions(roleDOMapper, rolePermissionDOMapper, permissionDOMapper);
        verify(valueOperations, never()).set(
                eq(RedisKeyConstants.buildRolePermissionsKey("common_user")),
                org.mockito.ArgumentMatchers.any()
        );
    }
}
