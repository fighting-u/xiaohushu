package com.hly.xiaohushu.auth.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 绑定阿里云短信签名和验证码模板配置。
 **/
@Data
@Component
@ConfigurationProperties(prefix = "aliyun.sms")
public class AliyunSmsProperties {

    // 短信签名
    private String signName;

    // 验证码短信模板编号
    private String templateCode;
}
