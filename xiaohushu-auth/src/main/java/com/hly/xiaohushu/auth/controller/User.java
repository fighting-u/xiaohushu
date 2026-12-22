package com.hly.xiaohushu.auth.controller;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 用于测试请求参数校验的用户信息。
 **/
@Data
public class User {

    // 昵称必填，不能只包含空白字符。
    @NotBlank(message = "昵称不能为空")
    private String nickName;

    private LocalDateTime createTime;
}
