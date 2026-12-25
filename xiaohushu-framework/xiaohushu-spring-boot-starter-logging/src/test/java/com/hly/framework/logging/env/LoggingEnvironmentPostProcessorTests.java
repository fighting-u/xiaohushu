package com.hly.framework.logging.env;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 统一日志配置环境后置处理器单元测试
 **/
class LoggingEnvironmentPostProcessorTests {

    /**
     * 待测试的环境后置处理器实例。
     */
    private final LoggingEnvironmentPostProcessor processor = new LoggingEnvironmentPostProcessor();

    /**
     * 未显式配置 logging.config 且无本地自定义文件时，应自动注入公共默认日志配置。
     */
    @Test
    void shouldSetDefaultLoggingConfigWhenAbsent() {
        StandardEnvironment environment = new StandardEnvironment();

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertThat(environment.getProperty(LoggingEnvironmentPostProcessor.LOGGING_CONFIG_PROPERTY))
                .isEqualTo(LoggingEnvironmentPostProcessor.DEFAULT_LOGGING_CONFIG);
    }

    /**
     * 已显式配置 logging.config 时，应保留用户配置而不覆盖。
     */
    @Test
    void shouldNotOverrideExistingLoggingConfig() {
        StandardEnvironment environment = new StandardEnvironment();
        String customConfig = "classpath:custom-logback.xml";
        environment.getPropertySources().addFirst(new MapPropertySource(
                "custom",
                Map.of(LoggingEnvironmentPostProcessor.LOGGING_CONFIG_PROPERTY, customConfig)
        ));

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertThat(environment.getProperty(LoggingEnvironmentPostProcessor.LOGGING_CONFIG_PROPERTY))
                .isEqualTo(customConfig);
    }
}
