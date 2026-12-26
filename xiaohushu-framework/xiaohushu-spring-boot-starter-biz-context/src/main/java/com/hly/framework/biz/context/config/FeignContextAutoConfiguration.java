package com.hly.framework.biz.context.config;

import com.hly.framework.biz.context.interceptor.FeignRequestInterceptor;
import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Feign 请求拦截器自动配置类，仅在类路径存在 OpenFeign 时注册 userId 透传拦截器。
 **/
@AutoConfiguration
@ConditionalOnClass(RequestInterceptor.class)
public class FeignContextAutoConfiguration {

    /**
     * 注册 Feign 请求拦截器，实现服务间调用透传当前用户 ID。
     *
     * @return Feign 请求拦截器实例
     */
    @Bean
    public FeignRequestInterceptor feignRequestInterceptor() {
        return new FeignRequestInterceptor();
    }
}
