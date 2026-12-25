package com.hly.xiaohushu.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 密码加密配置类，向 Spring 容器注册 BCryptPasswordEncoder。
 **/
@Configuration
public class PasswordEncoderConfig {

    /**
     * 创建密码编码器实例。
     *
     * @return 基于 BCrypt 随机盐哈希算法的密码编码器
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt 是一种安全且适合密码存储的哈希算法，每次加密时会自动生成随机盐值，防止彩虹表攻击
        return new BCryptPasswordEncoder();
    }
}
