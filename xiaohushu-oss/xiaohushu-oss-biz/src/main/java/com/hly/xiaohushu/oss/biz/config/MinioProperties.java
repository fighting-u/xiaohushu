package com.hly.xiaohushu.oss.biz.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: MinIO 对象存储配置属性类，绑定配置文件中 storage.minio 前缀下的连接信息
 **/
@ConfigurationProperties(prefix = "storage.minio")
@Component
@Data
public class MinioProperties {

    /**
     * MinIO 服务访问端点地址（例如 http://127.0.0.1:9000）。
     */
    private String endpoint;

    /**
     * MinIO 访问账号（Access Key）。
     */
    private String accessKey;

    /**
     * MinIO 访问密钥（Secret Key）。
     */
    private String secretKey;
}
