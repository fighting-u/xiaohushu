package com.hly.xiaohushu.auth.model.vo.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 用户登录/注册接口入参（支持手机号验证码或账号密码两种登录方式）。
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserLoginReqVO {

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "1[3-9][0-9]{9}", message = "手机号格式不正确")
    private String phone;

    /**
     * 登录验证码（验证码登录时必填）
     */
    private String code;

    /**
     * 登录密码（密码登录时必填）
     */
    private String password;

    /**
     * 登录类型（1：手机号验证码登录，2：账号密码登录）
     */
    @NotNull(message = "登录类型不能为空")
    private Integer type;
}
