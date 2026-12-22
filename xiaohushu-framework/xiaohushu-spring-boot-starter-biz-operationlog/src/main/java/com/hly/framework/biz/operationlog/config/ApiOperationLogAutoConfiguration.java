package com.hly.framework.biz.operationlog.config;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLogAspect;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 自动注册 API 请求日志切面。
 **/
@AutoConfiguration
public class ApiOperationLogAutoConfiguration {

    /**
     * 应用未自行提供日志切面时创建默认实现。
     *
     * @return API 请求日志切面
     */
    @Bean
    @ConditionalOnMissingBean
    public ApiOperationLogAspect apiOperationLogAspect() {
        return new ApiOperationLogAspect();
    }
}
