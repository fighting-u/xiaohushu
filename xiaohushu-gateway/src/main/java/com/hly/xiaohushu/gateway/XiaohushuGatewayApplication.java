package com.hly.xiaohushu.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 网关服务启动类
 **/
@SpringBootApplication
public class XiaohushuGatewayApplication {

    /**
     * 启动网关服务。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(XiaohushuGatewayApplication.class, args);
    }
}
