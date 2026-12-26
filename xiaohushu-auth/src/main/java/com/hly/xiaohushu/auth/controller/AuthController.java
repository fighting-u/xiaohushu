package com.hly.xiaohushu.auth.controller;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLog;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;
import com.hly.xiaohushu.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 认证接口控制器。
 **/
@RestController
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    /**
     * 认证业务服务
     */
    private final AuthService authService;

    /**
     * 用户登录/注册接口。
     *
     * @param userLoginReqVO 登录请求参数
     * @return 登录成功后的 Token 令牌
     */
    @PostMapping("/login")
    @ApiOperationLog(description = "用户登录/注册")
    public Response<String> loginAndRegister(@Validated @RequestBody UserLoginReqVO userLoginReqVO) {
        return authService.loginAndRegister(userLoginReqVO);
    }

    /**
     * 账号登出接口。
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    @ApiOperationLog(description = "账号登出")
    public Response<Void> logout() {
        return authService.logout();
    }

    /**
     * 修改密码接口。
     * <p>
     * TODO: 为方便后续在修改密码前接入手机号短信验证码校验，此接口保留在认证服务而非直接放到用户服务。
     *
     * @param updatePasswordReqVO 修改密码请求参数
     * @return 修改结果
     */
    @PostMapping("/password/update")
    @ApiOperationLog(description = "修改密码")
    public Response<Void> updatePassword(@Validated @RequestBody UpdatePasswordReqVO updatePasswordReqVO) {
        return authService.updatePassword(updatePasswordReqVO);
    }
}
