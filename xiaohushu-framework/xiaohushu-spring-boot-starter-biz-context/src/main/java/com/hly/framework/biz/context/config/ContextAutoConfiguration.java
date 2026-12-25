package com.hly.framework.biz.context.config;

import com.hly.framework.biz.context.filter.HeaderUserId2ContextFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 用户上下文自动配置类，在 Servlet 微服务中自动注册 HeaderUserId2ContextFilter
 **/
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ContextAutoConfiguration {

    /**
     * 注册用户 ID 上下文过滤器，拦截所有请求路径。
     *
     * @return Servlet 过滤器注册对象
     */
    @Bean
    @ConditionalOnMissingBean(name = "headerUserId2ContextFilterRegistration")
    public FilterRegistrationBean<HeaderUserId2ContextFilter> headerUserId2ContextFilterRegistration() {
        FilterRegistrationBean<HeaderUserId2ContextFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new HeaderUserId2ContextFilter());
        registration.addUrlPatterns("/*");
        return registration;
    }
}
