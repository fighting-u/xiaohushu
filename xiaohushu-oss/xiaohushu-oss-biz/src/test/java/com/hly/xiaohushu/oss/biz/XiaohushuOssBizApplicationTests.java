package com.hly.xiaohushu.oss.biz;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 对象存储服务启动验证测试
 **/
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false"
})
class XiaohushuOssBizApplicationTests {

    /**
     * Spring 环境对象，用于校验公共日志配置是否自动注入。
     */
    @Autowired
    private Environment environment;

    /**
     * 验证 Spring 应用上下文能够正常加载，且自动应用了统一日志 Starter 的默认配置。
     */
    @Test
    void contextLoads() {
        assertThat(environment.getProperty("logging.config"))
                .isEqualTo("classpath:xiaohushu-logback-spring.xml");
    }
}
