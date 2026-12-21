package com.hly.framework.common.response;

import com.hly.framework.common.exception.BaseExceptionInterface;
import com.hly.framework.common.exception.BizException;
import lombok.Data;

import java.io.Serializable;

/**
 * @author: hly
 * @date: 2026-12-21
 * @description: 统一封装接口的执行结果和响应数据。
 **/
@Data
public class Response<T> implements Serializable {

    private boolean success = true;
    private String message;
    private String errorCode;
    private T data;

    /**
     * 创建不携带数据的成功响应。
     *
     * @param <T> 响应数据类型
     * @return 成功响应
     */
    public static <T> Response<T> success() {
        return new Response<>();
    }

    /**
     * 创建携带数据的成功响应。
     *
     * @param <T> 响应数据类型
     * @param data 响应数据
     * @return 成功响应
     */
    public static <T> Response<T> success(T data) {
        Response<T> result = success();
        result.data = data;
        return result;
    }

    /**
     * 创建不包含错误码和错误消息的失败响应。
     *
     * @param <T> 响应数据类型
     * @return 失败响应
     */
    public static <T> Response<T> fail() {
        return fail(null, null);
    }

    /**
     * 创建仅包含错误消息的失败响应。
     *
     * @param <T> 响应数据类型
     * @param message 错误消息
     * @return 失败响应
     */
    public static <T> Response<T> fail(String message) {
        return fail(null, message);
    }

    /**
     * 创建包含错误码和错误消息的失败响应。
     *
     * @param <T> 响应数据类型
     * @param errorCode 错误码
     * @param message 错误消息
     * @return 失败响应
     */
    public static <T> Response<T> fail(String errorCode, String message) {
        Response<T> result = new Response<>();
        result.success = false;
        result.errorCode = errorCode;
        result.message = message;
        return result;
    }

    /**
     * 将业务异常转换为失败响应。
     *
     * @param <T> 响应数据类型
     * @param exception 业务异常
     * @return 失败响应
     */
    public static <T> Response<T> fail(BizException exception) {
        return fail(exception.getErrorCode(), exception.getErrorMessage());
    }

    /**
     * 根据业务错误定义创建失败响应。
     *
     * @param <T> 响应数据类型
     * @param error 业务错误定义
     * @return 失败响应
     */
    public static <T> Response<T> fail(BaseExceptionInterface error) {
        return fail(error.getErrorCode(), error.getErrorMessage());
    }
}
