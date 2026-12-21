package com.hly.framework.common.exception;

/**
 * @author: hly
 * @date: 2026-12-21
 * @description: 定义业务错误码和错误消息。
 **/
public interface BaseExceptionInterface {
    /**
     * 获取业务错误码。
     *
     * @return 业务错误码
     */
    String getErrorCode();

    /**
     * 获取业务错误消息。
     *
     * @return 业务错误消息
     */
    String getErrorMessage();
}
