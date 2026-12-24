package com.hly.xiaohushu.auth.runner;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.hly.framework.common.util.JsonUtils;
import com.hly.xiaohushu.auth.constant.RedisKeyConstants;
import com.hly.xiaohushu.auth.domain.dataobject.PermissionDO;
import com.hly.xiaohushu.auth.domain.dataobject.RoleDO;
import com.hly.xiaohushu.auth.domain.dataobject.RolePermissionDO;
import com.hly.xiaohushu.auth.domain.mapper.PermissionDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.RoleDOMapper;
import com.hly.xiaohushu.auth.domain.mapper.RolePermissionDOMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 项目启动时推送角色-权限集合数据到 Redis 中，供网关后续鉴权使用。
 **/
@Component
@Slf4j
@RequiredArgsConstructor
public class PushRolePermissions2RedisRunner implements ApplicationRunner {

    /**
     * Redis 操作模板
     */
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 角色表数据访问层
     */
    private final RoleDOMapper roleDOMapper;

    /**
     * 权限表数据访问层
     */
    private final PermissionDOMapper permissionDOMapper;

    /**
     * 角色权限关联表数据访问层
     */
    private final RolePermissionDOMapper rolePermissionDOMapper;

    /**
     * 服务启动完成后执行，同步所有启用角色对应的 APP 端按钮权限数据到 Redis。
     *
     * @param args 启动参数
     */
    @Override
    public void run(ApplicationArguments args) {
        log.info("==> 服务启动，开始同步角色权限数据到 Redis 中...");

        try {
            // 原子加锁控制：仅在标记 Key 不存在时设置值为 "1" 并设置 1 天过期时间，防止集群多实例重复同步
            boolean canPushed = Boolean.TRUE.equals(
                    redisTemplate.opsForValue().setIfAbsent(RedisKeyConstants.PUSH_PERMISSION_FLAG, "1", 1, TimeUnit.DAYS)
            );

            // 若加锁失败，说明近期已有其他实例完成同步，直接跳过
            if (!canPushed) {
                log.warn("==> 角色权限数据已经同步至 Redis 中，不再同步...");
                return;
            }

            // TODO: 当前采用三次单表查询在内存中组装角色-权限关系，后续可评估三表 JOIN 一次查询是否更高效
            // TODO: 后期需考虑数据库与 Redis 角色权限数据的缓存一致性维护（如角色/权限变更时主动刷新或失效对应缓存）
            // 1. 查询所有被启用的角色
            List<RoleDO> roleDOS = roleDOMapper.selectEnabledList();

            if (CollUtil.isNotEmpty(roleDOS)) {
                // 提取所有已启用角色的 ID 集合
                List<Long> roleIds = roleDOS.stream().map(RoleDO::getId).toList();

                // 2. 根据角色 ID 集合批量查询角色-权限关联记录
                List<RolePermissionDO> rolePermissionDOS = rolePermissionDOMapper.selectByRoleIds(roleIds);
                // 按角色 ID 分组，得到 Map<角色ID, 权限ID集合>
                Map<Long, List<Long>> roleIdPermissionIdsMap = rolePermissionDOS.stream().collect(
                        Collectors.groupingBy(
                                RolePermissionDO::getRoleId,
                                Collectors.mapping(RolePermissionDO::getPermissionId, Collectors.toList())
                        )
                );

                // 3. 查询 APP 端所有被启用的按钮权限
                List<PermissionDO> permissionDOS = permissionDOMapper.selectAppEnabledList();
                // 转换为 Map<权限ID, 权限DO>，方便按 ID 快速查找
                Map<Long, PermissionDO> permissionIdDOMap = permissionDOS.stream().collect(
                        Collectors.toMap(PermissionDO::getId, permissionDO -> permissionDO)
                );

                // 组织 角色标识 -> 权限标识列表 的映射关系
                Map<String, List<String>> roleKeyPermissionsMap = Maps.newHashMap();

                // 遍历所有启用的角色，组装对应的权限标识列表
                roleDOS.forEach(roleDO -> {
                    Long roleId = roleDO.getId();
                    String roleKey = roleDO.getRoleKey();
                    List<Long> permissionIds = roleIdPermissionIdsMap.get(roleId);
                    if (CollUtil.isNotEmpty(permissionIds)) {
                        List<String> permissionKeys = Lists.newArrayList();
                        permissionIds.forEach(permissionId -> {
                            // 仅收集已启用的 APP 端权限标识（未启用或非按钮权限在 Map 中不存在会被过滤）
                            PermissionDO permissionDO = permissionIdDOMap.get(permissionId);
                            if (Objects.nonNull(permissionDO)) {
                                permissionKeys.add(permissionDO.getPermissionKey());
                            }
                        });
                        roleKeyPermissionsMap.put(roleKey, permissionKeys);
                    }
                });

                // 将角色-权限标识集合以 JSON 字符串形式同步至 Redis，方便网关直接查询鉴权
                roleKeyPermissionsMap.forEach((roleKey, permissions) -> {
                    String key = RedisKeyConstants.buildRolePermissionsKey(roleKey);
                    redisTemplate.opsForValue().set(key, JsonUtils.toJsonString(permissions));
                });
            }

            log.info("==> 服务启动，成功同步角色权限数据到 Redis 中...");
        } catch (Exception e) {
            log.error("==> 同步角色权限数据到 Redis 中失败: ", e);
        }
    }
}
