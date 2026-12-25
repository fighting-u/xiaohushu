package com.hly.framework.logging.env;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 统一日志配置环境后置处理器，在业务服务未自定义日志配置时自动应用公共 Logback 配置
 **/
public class LoggingEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    /**
     * Spring Boot 日志配置文件路径属性名。
     */
    static final String LOGGING_CONFIG_PROPERTY = "logging.config";

    /**
     * 公共默认 Logback 配置文件路径。
     */
    static final String DEFAULT_LOGGING_CONFIG = "classpath:xiaohushu-logback-spring.xml";

    /**
     * 注入到 Environment 中的默认属性源名称。
     */
    private static final String PROPERTY_SOURCE_NAME = "xiaohushuLoggingDefaultProperties";

    /**
     * 业务服务自定义 Logback 配置文件的标准位置列表。
     */
    private static final List<String> STANDARD_LOGBACK_LOCATIONS = List.of(
            "logback-spring.xml",
            "logback.xml",
            "logback-spring.groovy",
            "logback.groovy"
    );

    /**
     * 在应用环境准备阶段检查并注入默认日志配置文件路径。
     *
     * @param environment 当前应用的可配置环境对象
     * @param application 当前启动的 SpringApplication 实例
     */
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // 如果业务服务已显式配置 logging.config，则尊重其配置，不做覆盖
        if (StringUtils.hasText(environment.getProperty(LOGGING_CONFIG_PROPERTY))) {
            return;
        }

        // 如果 classpath 根目录已存在业务服务自定义的 Logback 文件，则交由 Spring Boot 默认机制加载
        ClassLoader classLoader = application != null && application.getClassLoader() != null
                ? application.getClassLoader()
                : ClassUtils.getDefaultClassLoader();
        if (hasCustomLogbackConfig(classLoader)) {
            return;
        }

        // 以最低优先级注入公共默认日志配置文件，确保外部参数和环境变量始终可覆盖
        environment.getPropertySources().addLast(new MapPropertySource(
                PROPERTY_SOURCE_NAME,
                Map.of(LOGGING_CONFIG_PROPERTY, DEFAULT_LOGGING_CONFIG)
        ));
    }

    /**
     * 检查类路径下是否存在业务服务自定义的 Logback 配置文件。
     *
     * @param classLoader 类加载器
     * @return 存在自定义配置文件返回 true，否则返回 false
     */
    private boolean hasCustomLogbackConfig(ClassLoader classLoader) {
        if (classLoader == null) {
            return false;
        }
        for (String location : STANDARD_LOGBACK_LOCATIONS) {
            if (classLoader.getResource(location) != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * 返回最低优先级，确保在 application.yml 等配置加载完成后再判断是否需要注入默认值。
     *
     * @return 处理器执行顺序
     */
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
