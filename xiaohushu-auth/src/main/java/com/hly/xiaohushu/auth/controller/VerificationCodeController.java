package com.hly.xiaohushu.auth.controller;

import com.hly.framework.biz.operationlog.aspect.ApiOperationLog;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.model.vo.verificationcode.SendVerificationCodeReqVO;
import com.hly.xiaohushu.auth.service.VerificationCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 短信验证码接口。
 **/
@RestController
@RequiredArgsConstructor
public class VerificationCodeController {

    private final VerificationCodeService verificationCodeService;

    /**
     * 校验手机号并申请发送短信验证码。
     *
     * @param request 发送请求
     * @return 短信任务提交结果
     */
    @PostMapping("/verification/code/send")
    @ApiOperationLog(description = "发送短信验证码")
    public Response<Void> send(@RequestBody @Validated SendVerificationCodeReqVO request) {
        return verificationCodeService.send(request);
    }
}
