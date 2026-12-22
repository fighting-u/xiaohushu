package com.hly.xiaohushu.auth.controller;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLog;
import com.hly.framework.common.response.Response;
import org.springframework.web.bind.annotation.GetMapping;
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
}
