package com.hly.xiaohushu.oss.biz.enums;

import com.hly.framework.common.exception.BaseExceptionInterface;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 统一定义对象存储服务的错误码和提示信息
 **/
@Getter
@AllArgsConstructor
public enum ResponseCodeEnum implements BaseExceptionInterface {

    // ----------- 通用异常状态码（OSS 前缀用于区分对象存储服务与其他服务的错误码） -----------
    SYSTEM_ERROR("OSS-10000", "出错啦，后台小哥正在努力修复中..."),
    PARAM_NOT_VALID("OSS-10001", "参数错误"),

    // ----------- 业务异常状态码 -----------
    ;

    /**
     * 异常错误码。
     */
    private final String errorCode;

    /**
     * 异常提示信息。
     */
    private final String errorMessage;
}
