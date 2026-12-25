package com.hly.framework.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 统一 Web 异常处理配置属性类，支持按服务自定义错误码前缀
 **/
@Data
@ConfigurationProperties(prefix = "xiaohushu.web.exception")
public class WebExceptionProperties {

    /**
     * 服务专属错误码前缀（如 AUTH、OSS）；未配置时自动从 spring.application.name 推导。
     */
    private String serviceCode;
}
