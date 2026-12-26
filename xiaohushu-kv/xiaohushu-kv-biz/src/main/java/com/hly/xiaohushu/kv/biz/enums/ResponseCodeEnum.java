package com.hly.xiaohushu.kv.biz.enums;

import com.hly.framework.common.exception.BaseExceptionInterface;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: 统一定义 KV 键值存储服务的错误码和提示信息
 **/
@Getter
@AllArgsConstructor
public enum ResponseCodeEnum implements BaseExceptionInterface {

    // ----------- 通用异常状态码（KV 前缀用于区分 KV 服务与其他服务的错误码） -----------
    SYSTEM_ERROR("KV-10000", "出错啦，后台小哥正在努力修复中..."),
    PARAM_NOT_VALID("KV-10001", "参数错误"),

    // ----------- 业务异常状态码 -----------
    NOTE_CONTENT_NOT_FOUND("KV-20000", "该笔记内容不存在"),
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
