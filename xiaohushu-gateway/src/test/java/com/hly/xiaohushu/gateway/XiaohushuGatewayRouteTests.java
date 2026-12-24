package com.hly.xiaohushu.gateway;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 验证网关路由配置是否正确加载
 **/
@SpringBootTest
@TestPropertySource(properties = {
        // 单元测试阶段不连接外部 Nacos，仅验证网关路由配置
        "spring.cloud.nacos.discovery.enabled=false"
})
class XiaohushuGatewayRouteTests {

    /**
     * 路由定义定位器，用于读取已加载的网关路由配置。
     */
    @Resource
    private RouteDefinitionLocator routeDefinitionLocator;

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
    }
}
