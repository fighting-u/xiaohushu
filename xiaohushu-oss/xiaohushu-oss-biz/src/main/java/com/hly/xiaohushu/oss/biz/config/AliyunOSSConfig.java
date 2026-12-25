package com.hly.xiaohushu.oss.biz.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 阿里云 OSS 客户端配置类，负责按需初始化并注册 OSS 客户端 Bean
 **/
@Configuration
@RequiredArgsConstructor
public class AliyunOSSConfig {

    /**
     * 阿里云 OSS 连接属性配置。
     */
    private final AliyunOSSProperties aliyunOSSProperties;

    /**
     * 构建阿里云 OSS 客户端实例。
     * 声明为懒加载，避免在仅启用 MinIO 且未配置阿里云 AccessKey 时阻断服务启动，并在停机时自动关闭释放连接。
     *
     * @return 初始化完成的阿里云 OSS 客户端实例
     */
    @Bean(destroyMethod = "shutdown")
    @Lazy
    public OSS aliyunOSSClient() {
        // 设置阿里云访问凭证
        DefaultCredentialProvider credentialsProvider = CredentialsProviderFactory.newDefaultCredentialProvider(
                aliyunOSSProperties.getAccessKey(),
                aliyunOSSProperties.getSecretKey()
        );

        // 创建 OSSClient 实例
        return new OSSClientBuilder().build(aliyunOSSProperties.getEndpoint(), credentialsProvider);
    }
}
