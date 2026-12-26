package com.hly.xiaohushu.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 认证服务启动类
 **/
@SpringBootApplication
// 扫描小狐书各服务的 OpenFeign 客户端接口
@EnableFeignClients(basePackages = "com.hly.xiaohushu")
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
