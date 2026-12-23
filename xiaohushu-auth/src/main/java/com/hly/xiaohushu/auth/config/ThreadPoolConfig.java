package com.hly.xiaohushu.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 配置认证服务的异步任务线程池。
 **/
@Configuration
public class ThreadPoolConfig {

    /**
     * 创建认证服务的任务执行器，由 Spring 负责初始化和关闭。
     *
     * @return 认证服务的线程池任务执行器
     */
    @Bean(name = "taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程全部繁忙后先排队，队列满后才继续扩容至最大线程数。
        executor.setCorePoolSize(10);
        executor.setQueueCapacity(200);
        executor.setMaxPoolSize(50);
        // 超出核心线程数的空闲线程在 30 秒后回收。
        executor.setKeepAliveSeconds(30);
        executor.setThreadNamePrefix("AuthExecutor-");

        // 线程池运行期间达到容量上限时，由提交任务的线程执行，减缓提交速度。
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());

        // 关闭时继续处理已提交的任务，容器最多等待 60 秒，超时不会强制终止任务。
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        return executor;
    }
}
