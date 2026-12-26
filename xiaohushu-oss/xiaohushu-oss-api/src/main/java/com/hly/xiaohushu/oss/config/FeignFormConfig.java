package com.hly.xiaohushu.oss.config;

import feign.codec.Encoder;
import feign.form.spring.SpringFormEncoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Feign 表单与文件上传编码器配置（仅通过 @FeignClient(configuration = ...) 按需生效）。
 **/
public class FeignFormConfig {

    /**
     * 注册支持 multipart/form-data 文件流与常规 JSON 编码的 Feign 编码器。
     *
     * @param messageConverters Spring Boot 消息转换器工厂
     * @return Feign 编码器实例
     */
    @Bean
    public Encoder feignFormEncoder(ObjectFactory<HttpMessageConverters> messageConverters) {
        return new SpringFormEncoder(new SpringEncoder(messageConverters));
    }
}
