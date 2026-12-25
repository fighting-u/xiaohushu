package com.hly.xiaohushu.oss.biz.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 阿里云 OSS 对象存储配置属性类，绑定配置文件中 storage.aliyun-oss 前缀下的连接信息
 **/
@ConfigurationProperties(prefix = "storage.aliyun-oss")
@Component
@Data
public class AliyunOSSProperties {

    /**
     * 阿里云 OSS 访问域名（例如 oss-cn-hangzhou.aliyuncs.com）。
     */
    private String endpoint;

    /**
     * 阿里云访问账号（AccessKey ID）。
     */
    private String accessKey;

    /**
     * 阿里云访问密钥（AccessKey Secret）。
     */
    private String secretKey;
}
