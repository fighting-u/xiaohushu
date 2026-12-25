package com.hly.framework.web.config;

import com.hly.framework.web.exception.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 统一 Web 自动配置类，仅在 Servlet Web 环境下自动装配公共全局异常处理器
 **/
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(WebExceptionProperties.class)
public class XiaohushuWebAutoConfiguration {

    /**
     * 注册公共全局异常处理器 Bean，并自动推导当前微服务的错误码前缀。
     *
     * @param properties  Web 异常处理配置属性
     * @param environment Spring 环境对象，用于读取 spring.application.name
     * @return 全局异常处理器实例
     */
    @Bean
    @ConditionalOnMissingBean(GlobalExceptionHandler.class)
    public GlobalExceptionHandler globalExceptionHandler(WebExceptionProperties properties, Environment environment) {
        String serviceCode = resolveServiceCode(properties, environment);
        return new GlobalExceptionHandler(serviceCode);
    }

    /**
     * 解析当前微服务的错误码前缀：优先读取显式配置，其次从 spring.application.name 末段提取并转为大写。
     *
     * @param properties  Web 异常处理配置属性
     * @param environment Spring 环境对象
     * @return 服务错误码前缀（如 AUTH、OSS、SYS）
     */
    public static String resolveServiceCode(WebExceptionProperties properties, Environment environment) {
        // 1. 优先使用显式配置的 xiaohushu.web.exception.service-code
        if (properties != null && StringUtils.hasText(properties.getServiceCode())) {
            return properties.getServiceCode().trim().toUpperCase(Locale.ROOT);
        }

        // 2. 其次从 spring.application.name 提取末段（如 xiaohushu-auth -> AUTH，xiaohushu-oss -> OSS）
        String applicationName = environment != null ? environment.getProperty("spring.application.name") : null;
        if (StringUtils.hasText(applicationName)) {
            String trimmed = applicationName.trim();
            int lastDash = trimmed.lastIndexOf('-');
            String suffix = lastDash >= 0 && lastDash < trimmed.length() - 1
                    ? trimmed.substring(lastDash + 1)
                    : trimmed;
            return suffix.toUpperCase(Locale.ROOT);
        }

        // 3. 均未配置时回退为 SYS
        return GlobalExceptionHandler.DEFAULT_SERVICE_CODE;
    }
}
