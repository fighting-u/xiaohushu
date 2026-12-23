package com.hly.xiaohushu.auth.service;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.model.vo.verificationcode.SendVerificationCodeReqVO;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 短信验证码业务接口。
 **/
public interface VerificationCodeService {

    /**
     * 向指定手机号发送验证码。
     *
     * @param request 发送请求
     * @return 发送结果
     * @throws BizException 同一手机号请求过于频繁时抛出
     */
    Response<Void> send(SendVerificationCodeReqVO request);
}
