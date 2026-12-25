package com.hly.xiaohushu.auth.controller;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLog;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.model.vo.user.UpdatePasswordReqVO;
import com.hly.xiaohushu.auth.model.vo.user.UserLoginReqVO;
import com.hly.xiaohushu.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: hly
 * @date: 2026-12-24
 * @description: 用户认证接口控制器。
 **/
@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    /**
     * 用户认证业务服务
     */
    private final UserService userService;

    /**
     * 用户登录/注册接口。
     *
     * @param userLoginReqVO 登录请求参数
     * @return 登录成功后的 Token 令牌
     */
    @PostMapping("/login")
    @ApiOperationLog(description = "用户登录/注册")
    public Response<String> loginAndRegister(@Validated @RequestBody UserLoginReqVO userLoginReqVO) {
        return userService.loginAndRegister(userLoginReqVO);
    }

    /**
     * 账号登出接口。
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    @ApiOperationLog(description = "账号登出")
    public Response<Void> logout() {
        return userService.logout();
    }

    /**
     * 修改密码接口。
     *
     * @param updatePasswordReqVO 修改密码请求参数
     * @return 修改结果
     */
    @PostMapping("/password/update")
    @ApiOperationLog(description = "修改密码")
    public Response<Void> updatePassword(@Validated @RequestBody UpdatePasswordReqVO updatePasswordReqVO) {
        return userService.updatePassword(updatePasswordReqVO);
    }
}
