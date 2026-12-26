package com.hly.xiaohushu.user.biz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 用户服务启动类
 **/
@SpringBootApplication
// 扫描用户服务的 Mapper 接口并注册为 Spring Bean
@MapperScan("com.hly.xiaohushu.user.biz.domain.mapper")
// 扫描小狐书各服务的 OpenFeign 客户端接口
@EnableFeignClients(basePackages = "com.hly.xiaohushu")
public class XiaohushuUserBizApplication {

    /**
     * 启动用户服务。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(XiaohushuUserBizApplication.class, args);
    }
}
