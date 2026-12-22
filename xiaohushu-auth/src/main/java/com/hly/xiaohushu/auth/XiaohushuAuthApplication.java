package com.hly.xiaohushu.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 认证服务启动类
 **/
@SpringBootApplication
// 扫描认证服务的 Mapper 接口并注册为 Spring Bean
@MapperScan("com.hly.xiaohushu.auth.domain.mapper")
public class XiaohushuAuthApplication {

    /**
     * 启动认证服务。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(XiaohushuAuthApplication.class, args);
    }
}
