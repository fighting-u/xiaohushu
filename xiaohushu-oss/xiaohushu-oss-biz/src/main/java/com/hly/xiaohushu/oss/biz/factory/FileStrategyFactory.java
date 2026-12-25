package com.hly.xiaohushu.oss.biz.factory;

import com.aliyun.oss.OSS;
import com.hly.xiaohushu.oss.biz.config.AliyunOSSProperties;
import com.hly.xiaohushu.oss.biz.config.MinioProperties;
import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import com.hly.xiaohushu.oss.biz.strategy.impl.AliyunOSSFileStrategy;
import com.hly.xiaohushu.oss.biz.strategy.impl.MinioFileStrategy;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件策略工厂类，根据 Nacos 动态配置按需创建并刷新对应的对象存储策略 Bean
 **/
@Configuration
@RefreshScope
@RequiredArgsConstructor
public class FileStrategyFactory {

    /**
     * MinIO 连接配置属性。
     */
    private final MinioProperties minioProperties;

    /**
     * MinIO 客户端提供器，仅在启用 minio 策略时按需获取。
     */
    private final ObjectProvider<MinioClient> minioClientProvider;

    /**
     * 阿里云 OSS 连接配置属性。
     */
    private final AliyunOSSProperties aliyunOSSProperties;

    /**
     * 阿里云 OSS 客户端提供器，仅在启用 aliyun 策略时按需获取，避免未配置凭证时提前初始化。
     */
    private final ObjectProvider<OSS> ossClientProvider;

    /**
     * 当前启用的对象存储类型配置（如 minio、aliyun）。
     */
    @Value("${storage.type}")
    private String strategyType;

    /**
     * 根据配置的存储类型实例化对应的文件策略实现类并交由 Spring 容器管理，支持配置变更时动态刷新。
     *
     * @return 文件存储策略实现类实例
     * @throws IllegalArgumentException 当配置的存储类型不受支持时抛出
     */
    @Bean
    @RefreshScope
    public FileStrategy getFileStrategy() {
        // 按需实例化对应存储策略，避免将未启用的策略 Bean 和客户端全部加载到容器中
        if (Objects.equals(strategyType, "minio")) {
            return new MinioFileStrategy(minioProperties, minioClientProvider.getObject());
        } else if (Objects.equals(strategyType, "aliyun")) {
            return new AliyunOSSFileStrategy(aliyunOSSProperties, ossClientProvider.getObject());
        }

        throw new IllegalArgumentException("不可用的存储类型");
    }
}
