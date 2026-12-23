package com.hly.xiaohushu.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 验证认证服务线程池的注册和异步执行。
 **/
class ThreadPoolConfigTests {

    /**
     * 仅加载线程池配置，确认任务在认证服务的工作线程上执行。
     *
     * @throws Exception 任务执行失败、等待超时或被中断时抛出
     */
    @Test
    void executesTaskOnAuthThread() throws Exception {
        try (var context = new AnnotationConfigApplicationContext(ThreadPoolConfig.class)) {
            var executor = context.getBean("taskExecutor", ThreadPoolTaskExecutor.class);
            var threadName = executor.submit(() -> Thread.currentThread().getName());

            // 等待任务实际执行完成，避免依赖固定的休眠时间。
            assertThat(threadName.get(5, TimeUnit.SECONDS)).startsWith("AuthExecutor-");
        }
    }
}
