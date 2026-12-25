package com.hly.xiaohushu.oss.biz.factory;

import com.hly.xiaohushu.oss.biz.strategy.FileStrategy;
import com.hly.xiaohushu.oss.biz.strategy.impl.AliyunOSSFileStrategy;
import com.hly.xiaohushu.oss.biz.strategy.impl.MinioFileStrategy;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 文件策略工厂类，根据 Nacos 动态配置按需创建并刷新对应的对象存储策略 Bean
 **/
@Configuration
@RefreshScope
public class FileStrategyFactory {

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
        // 按需实例化对应存储策略，避免将未启用的策略 Bean 全部加载到容器中
        if (StringUtils.equals(strategyType, "minio")) {
            return new MinioFileStrategy();
        } else if (StringUtils.equals(strategyType, "aliyun")) {
            return new AliyunOSSFileStrategy();
        }

        throw new IllegalArgumentException("不可用的存储类型");
    }
}
