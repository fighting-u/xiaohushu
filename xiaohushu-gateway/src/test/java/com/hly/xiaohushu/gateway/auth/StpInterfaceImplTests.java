package com.hly.xiaohushu.gateway.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hly.xiaohushu.gateway.constant.RedisKeyConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 验证网关 StpInterfaceImpl 从 Redis 查询用户角色与权限集合的逻辑
 **/
@ExtendWith(MockitoExtension.class)
class StpInterfaceImplTests {

    /**
     * 模拟 Redis 操作模板
     */
    @Mock
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 模拟 Redis 字符串值操作对象
     */
    @Mock
    private ValueOperations<String, String> valueOperations;

    /**
     * 待测 Sa-Token 权限接口实现
     */
    private StpInterfaceImpl stpInterface;

    /**
     * 每个测试前初始化待测对象并注入依赖。
     */
    @BeforeEach
    void setUp() {
        stpInterface = new StpInterfaceImpl();
        ReflectionTestUtils.setField(stpInterface, "redisTemplate", redisTemplate);
        ReflectionTestUtils.setField(stpInterface, "objectMapper", new ObjectMapper());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    /**
     * 验证能根据用户 ID 从 Redis 查询并解析角色标识集合。
     */
    @Test
    void testGetRoleList() {
        String userRolesKey = RedisKeyConstants.buildUserRoleKey(10001L);
        when(valueOperations.get(userRolesKey)).thenReturn("[\"common_user\",\"admin\"]");

        List<String> roles = stpInterface.getRoleList(10001L, "login");

        assertThat(roles).containsExactly("common_user", "admin");
    }

    /**
     * 验证 Redis 中不存在用户角色数据时返回空集合。
     */
    @Test
    void testGetRoleListWhenMissing() {
        String userRolesKey = RedisKeyConstants.buildUserRoleKey(10002L);
        when(valueOperations.get(userRolesKey)).thenReturn(null);

        List<String> roles = stpInterface.getRoleList(10002L, "login");

        assertThat(roles).isEmpty();
    }

    /**
     * 验证能先查角色再通过 multiGet 批量汇总权限集合，并忽略空值条目。
     */
    @Test
    void testGetPermissionList() {
        String userRolesKey = RedisKeyConstants.buildUserRoleKey(10001L);
        when(valueOperations.get(userRolesKey)).thenReturn("[\"common_user\",\"guest\"]");

        List<String> expectedPermKeys = List.of(
                RedisKeyConstants.buildRolePermissionsKey("common_user"),
                RedisKeyConstants.buildRolePermissionsKey("guest")
        );
        when(valueOperations.multiGet(expectedPermKeys)).thenReturn(
                Arrays.asList("[\"app:note:publish\",\"app:comment:publish\"]", null)
        );

        List<String> permissions = stpInterface.getPermissionList(10001L, "login");

        assertThat(permissions).containsExactly("app:note:publish", "app:comment:publish");
    }
}
