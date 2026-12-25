package com.hly.xiaohushu.gateway.auth;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.exception.SaTokenException;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: Sa-Token 网关全局权限认证配置类
 **/
@Configuration
@Slf4j
public class SaTokenConfigure {

    /**
     * 注册 Sa-Token 响应式全局过滤器，对网关请求统一执行登录校验；
     * 鉴权异常直接向外抛出，由 GlobalExceptionHandler 统一按 401 / 403 与标准 Response 格式返回。
     *
     * @return Sa-Token 响应式全局过滤器
     */
    @Bean
    public SaReactorFilter getSaReactorFilter() {
        return new SaReactorFilter()
                // 拦截所有请求路径
                .addInclude("/**")
                // 鉴权规则：每次请求进入网关时触发
                .setAuth(obj -> {
                    log.info("==================> SaReactorFilter, Path: {}", SaHolder.getRequest().getRequestPath());

                    // 登录校验：放行登录与发送验证码接口，其余接口均校验登录态
                    SaRouter.match("/**")
                            .notMatch("/auth/user/login")
                            .notMatch("/auth/verification/code/send")
                            .check(r -> StpUtil.checkLogin());

                    // 权限认证：后续按具体业务接口补充对应权限校验（如笔记发布、评论等）
                    // SaRouter.match("/note/publish", r -> StpUtil.checkPermission("app:note:publish"));
                })
                // 异常处理：透传原始异常给 GlobalExceptionHandler，避免 SaReactorFilter 默认再包一层 SaTokenException
                .setError(e -> {
                    if (e instanceof RuntimeException runtimeException) {
                        throw runtimeException;
                    }
                    throw new SaTokenException(e);
                });
    }
}
