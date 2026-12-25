package com.hly.xiaohushu.oss.biz.config;

import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: MinIO 客户端配置类，负责初始化并注册 MinioClient Bean
 **/
@Configuration
@RequiredArgsConstructor
public class MinioConfig {

    /**
     * MinIO 连接属性配置。
     */
    private final MinioProperties minioProperties;

    /**
     * 构建并注册 MinIO 客户端实例。
     *
     * @return 初始化完成的 MinioClient 实例
     */
    @Bean
    public MinioClient minioClient() {
        // 使用配置的端点与凭证构建 MinIO 客户端
        return MinioClient.builder()
                .endpoint(minioProperties.getEndpoint())
                .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                .build();
    }
}
