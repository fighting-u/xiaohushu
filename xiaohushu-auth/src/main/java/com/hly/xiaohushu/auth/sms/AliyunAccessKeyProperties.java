package com.hly.xiaohushu.auth.sms;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 绑定阿里云访问密钥。
 **/
@Component
@ConfigurationProperties(prefix = "aliyun")
@Getter
@Setter
public class AliyunAccessKeyProperties {

    // 访问密钥从环境变量读取。
    private String accessKeyId;
    private String accessKeySecret;
}
