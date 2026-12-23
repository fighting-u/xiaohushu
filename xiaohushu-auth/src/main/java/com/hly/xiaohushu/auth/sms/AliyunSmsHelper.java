package com.hly.xiaohushu.auth.sms;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.teautil.models.RuntimeOptions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author: hly
 * @date: 2026-12-23
 * @description: 通过阿里云号码认证服务发送本地生成的验证码。
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class AliyunSmsHelper {

    private final Client smsClient;
    private final AliyunSmsProperties aliyunSmsProperties;

    /**
     * 使用配置的签名和模板发送短信。
     *
     * @param phone 接收手机号
     * @param templateParam 模板参数 JSON
     * @return 阿里云是否受理
     */
    public boolean sendMessage(String phone, String templateParam) {
        var request = new SendSmsVerifyCodeRequest()
                .setSignName(aliyunSmsProperties.getSignName())
                .setTemplateCode(aliyunSmsProperties.getTemplateCode())
                .setPhoneNumber(phone)
                .setTemplateParam(templateParam);

        try {
            var body = smsClient.sendSmsVerifyCodeWithOptions(request, new RuntimeOptions()).getBody();
            if (Boolean.TRUE.equals(body.getSuccess()) && "OK".equals(body.getCode())) {
                return true;
            }
            log.warn("短信发送失败，错误码={}", body.getCode());
        } catch (Exception e) {
            // 避免异常正文泄露手机号和验证码。
            log.error("短信发送异常，类型={}", e.getClass().getSimpleName());
        }
        return false;
    }
}
