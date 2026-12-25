package com.hly.xiaohushu.gateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 验证网关用户 ID 透传过滤器的正常注入与防伪造请求头清理逻辑
 **/
class AddUserId2HeaderFilterTests {

    /**
     * 验证已登录请求会将可信用户 ID 写入 userId 请求头。
     */
    @Test
    void testAddsTrustedUserIdWhenLoggedIn() {
        AddUserId2HeaderFilter filter = createFilterWithLoginId(10001L);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/note/publish")
        );

        ServerWebExchange forwarded = runFilter(filter, exchange);

        assertThat(forwarded.getRequest().getHeaders().get(AddUserId2HeaderFilter.HEADER_USER_ID))
                .containsExactly("10001");
    }

    /**
     * 验证已登录请求若携带客户端伪造的 userId 请求头，会被替换为网关解析的可信用户 ID。
     */
    @Test
    void testOverwritesSpoofedUserIdWhenLoggedIn() {
        AddUserId2HeaderFilter filter = createFilterWithLoginId(10001L);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/note/publish")
                        .header(AddUserId2HeaderFilter.HEADER_USER_ID, "99999")
        );

        ServerWebExchange forwarded = runFilter(filter, exchange);

        assertThat(forwarded.getRequest().getHeaders().get(AddUserId2HeaderFilter.HEADER_USER_ID))
                .containsExactly("10001");
    }

    /**
     * 验证未登录（匿名）请求携带客户端伪造的 userId 请求头时，会被彻底清除。
     */
    @Test
    void testStripsSpoofedUserIdWhenAnonymous() {
        AddUserId2HeaderFilter filter = createFilterWithLoginId(null);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/auth/user/login")
                        .header(AddUserId2HeaderFilter.HEADER_USER_ID, "99999")
        );

        ServerWebExchange forwarded = runFilter(filter, exchange);

        assertThat(forwarded.getRequest().getHeaders().containsKey(AddUserId2HeaderFilter.HEADER_USER_ID))
                .isFalse();
    }

    /**
     * 构造返回固定登录 ID 的测试过滤器实例。
     *
     * @param loginId 模拟的登录用户 ID，未登录时传 null
     * @return 测试用过滤器实例
     */
    private AddUserId2HeaderFilter createFilterWithLoginId(Object loginId) {
        return new AddUserId2HeaderFilter() {
            @Override
            protected Object resolveLoginId(ServerWebExchange exchange) {
                return loginId;
            }
        };
    }

    /**
     * 执行过滤器并捕获传递给下一个节点的 ServerWebExchange。
     *
     * @param filter   待测过滤器
     * @param exchange 初始请求上下文
     * @return 透传给下游的请求上下文
     */
    private ServerWebExchange runFilter(AddUserId2HeaderFilter filter, ServerWebExchange exchange) {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = nextExchange -> {
            captured.set(nextExchange);
            return Mono.empty();
        };
        filter.filter(exchange, chain).block();
        return captured.get();
    }
}
