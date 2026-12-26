package com.hly.xiaohushu.kv.biz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: KV 键值存储服务启动类
 **/
@SpringBootApplication
public class XiaohushuKVBizApplication {

    /**
     * 启动 KV 键值存储服务。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(XiaohushuKVBizApplication.class, args);
    }
}
