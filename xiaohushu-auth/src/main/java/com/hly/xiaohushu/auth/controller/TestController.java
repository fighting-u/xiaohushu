package com.hly.xiaohushu.auth.controller;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLog;
import com.hly.framework.common.response.Response;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: hly
 * @date: 2026-12-21
 * @description: 测试认证服务的统一响应格式。
 **/
@RestController
public class TestController {

    /**
     * 返回测试问候语。
     *
     * @return 包含问候语的成功响应
     */
    @GetMapping("/test")
    @ApiOperationLog(description = "测试接口")
    public Response<String> test() {
        return Response.success("Hello, 小狐书");
    }

    /**
     * 校验用户信息并返回校验通过的请求数据。
     *
     * @param user 待校验的用户信息
     * @return 包含用户信息的成功响应
     */
    @PostMapping("/test2")
    @ApiOperationLog(description = "测试接口2")
    public Response<User> test2(@RequestBody @Validated User user) {
        return Response.success(user);
    }
}
