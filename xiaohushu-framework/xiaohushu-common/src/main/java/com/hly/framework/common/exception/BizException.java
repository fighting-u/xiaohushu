package com.hly.framework.common.exception;

import lombok.Getter;

/**
 * @author: hly
 * @date: 2026-12-21
 * @description: 封装业务错误码和错误消息的运行时异常。
 **/
@Getter
public class BizException extends RuntimeException implements BaseExceptionInterface {

    private final String errorCode;

    /**
     * 根据业务错误定义创建异常。
     *
     * @param error 业务错误定义
     */
    public BizException(BaseExceptionInterface error) {
        super(error.getErrorMessage());
        this.errorCode = error.getErrorCode();
    }

    /**
     * 获取创建异常时传入的错误消息。
     *
     * @return 业务错误消息
     */
    @Override
    public String getErrorMessage() {
        return getMessage();
    }
}
