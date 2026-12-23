package com.hly.xiaohushu.auth.sms;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.teaopenapi.models.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 创建认证服务共用的阿里云号码认证客户端。
 **/
@Configuration
public class AliyunSmsClientConfig {

    /**
     * 创建阿里云号码认证客户端，供短信工具类注入。
     *
     * @param properties 阿里云访问密钥
     * @return 短信客户端
     * @throws Exception SDK 客户端初始化失败时抛出
     */
    @Bean
    public Client smsClient(AliyunAccessKeyProperties properties) throws Exception {
        Config config = new Config()
                .setAccessKeyId(properties.getAccessKeyId())
                .setAccessKeySecret(properties.getAccessKeySecret())
                .setEndpoint("dypnsapi.aliyuncs.com");
        return new Client(config);
    }
}
