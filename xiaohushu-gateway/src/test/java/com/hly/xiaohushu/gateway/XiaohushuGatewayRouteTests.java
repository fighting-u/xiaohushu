package com.hly.xiaohushu.gateway;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.stp.StpInterface;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 验证网关路由与 Sa-Token 鉴权配置是否正确加载
 **/
@SpringBootTest
@TestPropertySource(properties = {
        // 单元测试阶段不连接外部 Nacos，仅验证网关路由与鉴权配置
        "spring.cloud.nacos.discovery.enabled=false"
})
class XiaohushuGatewayRouteTests {

    /**
     * 路由定义定位器，用于读取已加载的网关路由配置。
     */
    @Resource
    private RouteDefinitionLocator routeDefinitionLocator;

    /**
     * Sa-Token 响应式全局鉴权过滤器。
     */
    @Resource
    private SaReactorFilter saReactorFilter;

    /**
     * Sa-Token 自定义权限数据源。
     */
    @Resource
    private StpInterface stpInterface;

    /**
     * 公共 Redis Starter 自动装配的 RedisTemplate。
     */
    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 验证认证服务路由已加载，包含正确的转发目标、路径断言和去前缀过滤器。
     */
    @Test
    void testAuthRouteLoaded() {
        List<RouteDefinition> routes = routeDefinitionLocator.getRouteDefinitions()
                .collectList()
                .block();

        assertThat(routes).isNotNull();
        RouteDefinition authRoute = routes.stream()
                .filter(route -> "auth".equals(route.getId()))
                .findFirst()
                .orElse(null);

        assertThat(authRoute).isNotNull();
        assertThat(authRoute.getUri().toString()).isEqualTo("lb://xiaohushu-auth");
        assertThat(authRoute.getPredicates())
                .anySatisfy(predicate -> {
                    assertThat(predicate.getName()).isEqualTo("Path");
                    assertThat(predicate.getArgs().values()).contains("/auth/**");
                });
        assertThat(authRoute.getFilters())
                .anySatisfy(filter -> {
                    assertThat(filter.getName()).isEqualTo("StripPrefix");
                    assertThat(filter.getArgs().values()).contains("1");
                });

        RouteDefinition userRoute = routes.stream()
                .filter(route -> "user".equals(route.getId()))
                .findFirst()
                .orElse(null);

        assertThat(userRoute).isNotNull();
        assertThat(userRoute.getUri().toString()).isEqualTo("lb://xiaohushu-user");
        assertThat(userRoute.getPredicates())
                .anySatisfy(predicate -> {
                    assertThat(predicate.getName()).isEqualTo("Path");
                    assertThat(predicate.getArgs().values()).contains("/user/**");
                });
        assertThat(userRoute.getFilters())
                .anySatisfy(filter -> {
                    assertThat(filter.getName()).isEqualTo("StripPrefix");
                    assertThat(filter.getArgs().values()).contains("1");
                });
    }

    /**
     * 验证 Sa-Token 全局过滤器、自定义权限扩展及 Token 配置已正确加载。
     */
    @Test
    void testSaTokenAuthBeansLoaded() {
        assertThat(saReactorFilter).isNotNull();
        assertThat(stpInterface).isNotNull();

        SaTokenConfig config = SaManager.getConfig();
        assertThat(config.getTokenName()).isEqualTo("Authorization");
        assertThat(config.getTokenPrefix()).isEqualTo("Bearer");
        assertThat(config.getTokenStyle()).isEqualTo("random-64");
        assertThat(config.getIsReadHeader()).isTrue();
        assertThat(config.getIsReadCookie()).isFalse();
        assertThat(config.getIsReadBody()).isFalse();

        // 验证公共 Redis Starter 自动装配的序列化器已覆盖 Spring Boot 默认 JDK 序列化器
        assertThat(redisTemplate.getKeySerializer()).isInstanceOf(StringRedisSerializer.class);
        assertThat(redisTemplate.getValueSerializer()).isInstanceOf(Jackson2JsonRedisSerializer.class);
    }
}
