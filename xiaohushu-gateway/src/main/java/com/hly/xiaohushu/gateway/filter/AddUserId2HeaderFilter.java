package com.hly.xiaohushu.gateway.filter;

import cn.dev33.satoken.reactor.context.SaReactorSyncHolder;
import cn.dev33.satoken.stp.StpUtil;
import com.hly.framework.common.constant.GlobalConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 网关全局过滤器：转发请求时清除客户端伪造的 userId 请求头，并将已登录用户的可信 ID 透传给下游服务
 **/
@Component
@Slf4j
public class AddUserId2HeaderFilter implements GlobalFilter {

    /**
     * 透传给下游服务的用户 ID 请求头名称（复用公共常量）
     */
    public static final String HEADER_USER_ID = GlobalConstants.USER_ID;

    /**
     * 解析当前请求对应的登录用户 ID，并写入下游请求头；
     * 无论是否登录，都会先移除客户端自带的 userId 请求头以防身份伪造。
     *
     * @param exchange 当前 WebFlux 请求上下文
     * @param chain    网关过滤器链
     * @return 过滤器链异步执行结果
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("==================> AddUserId2HeaderFilter");

        // 在 Reactor 环境中临时绑定当前 exchange 到 Sa-Token 上下文，安全读取登录 ID（未登录返回 null，不吞掉 Redis 等系统异常）
        Object loginId = resolveLoginId(exchange);

        if (Objects.nonNull(loginId)) {
            log.info("## 当前登录的用户 ID: {}", loginId);
        }

        // 先移除客户端可能伪造的 userId 请求头；已登录时再写入可信的 userId
        ServerWebExchange newExchange = exchange.mutate()
                .request(builder -> builder.headers(headers -> {
                    headers.remove(HEADER_USER_ID);
                    if (Objects.nonNull(loginId)) {
                        headers.set(HEADER_USER_ID, String.valueOf(loginId));
                    }
                }))
                .build();

        return chain.filter(newExchange);
    }

    /**
     * 从当前请求上下文中解析登录用户 ID，未登录时返回 null。
     *
     * @param exchange 当前 WebFlux 请求上下文
     * @return 登录用户 ID，未登录时为 null
     */
    protected Object resolveLoginId(ServerWebExchange exchange) {
        return SaReactorSyncHolder.setContext(exchange, StpUtil::getLoginIdDefaultNull);
    }
}
