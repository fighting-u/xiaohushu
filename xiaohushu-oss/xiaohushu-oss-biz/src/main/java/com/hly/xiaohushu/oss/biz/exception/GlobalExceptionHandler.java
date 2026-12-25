package com.hly.xiaohushu.oss.biz.exception;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.oss.biz.enums.ResponseCodeEnum;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.StringJoiner;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 将对象存储服务的控制器异常转换为统一的失败响应
 **/
@Slf4j
@RestControllerAdvice(basePackages = "com.hly.xiaohushu.oss.biz")
public class GlobalExceptionHandler {

    /**
     * 捕获自定义业务异常，保留业务异常定义的错误码和提示信息。
     *
     * @param request 当前 HTTP 请求
     * @param e       业务异常
     * @return 业务失败响应
     */
    @ExceptionHandler(BizException.class)
    public Response<Object> handleBizException(HttpServletRequest request, BizException e) {
        log.warn("业务处理失败 路径={} 错误码={} 提示={}", request.getRequestURI(), e.getErrorCode(), e.getErrorMessage());
        return Response.fail(e);
    }

    /**
     * 汇总请求参数的校验错误。
     *
     * @param request 当前 HTTP 请求
     * @param e       参数校验异常
     * @return 包含校验提示的失败响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Response<Object> handleMethodArgumentNotValidException(HttpServletRequest request,
                                                                  MethodArgumentNotValidException e) {
        ResponseCodeEnum code = ResponseCodeEnum.PARAM_NOT_VALID;
        StringJoiner messages = new StringJoiner("；").setEmptyValue(code.getErrorMessage());
        // 统一拼接字段级与对象级校验失败提示
        for (var error : e.getBindingResult().getAllErrors()) {
            String prefix = error instanceof FieldError field ? field.getField() + " " : "";
            messages.add(prefix + (error.getDefaultMessage() == null ? code.getErrorMessage() : error.getDefaultMessage()));
        }
        log.warn("参数校验失败 路径={} 错误码={} 提示={}", request.getRequestURI(), code.getErrorCode(), messages);
        return Response.fail(code.getErrorCode(), messages.toString());
    }

    /**
     * 捕获 Guava Preconditions 等抛出的非法参数异常。
     *
     * @param request 当前 HTTP 请求
     * @param e       非法参数异常
     * @return 参数错误响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Response<Object> handleIllegalArgumentException(HttpServletRequest request, IllegalArgumentException e) {
        String errorCode = ResponseCodeEnum.PARAM_NOT_VALID.getErrorCode();
        String errorMessage = e.getMessage();
        log.warn("参数校验失败 路径={} 错误码={} 提示={}", request.getRequestURI(), errorCode, errorMessage);
        return Response.fail(errorCode, errorMessage);
    }

    /**
     * 处理请求体缺失或格式解析失败异常。
     *
     * @param request 当前 HTTP 请求
     * @return 参数错误响应
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Response<Object> handleUnreadableBody(HttpServletRequest request) {
        log.warn("请求体解析失败 路径={}", request.getRequestURI());
        return Response.fail(ResponseCodeEnum.PARAM_NOT_VALID);
    }

    /**
     * 捕获其他未预期异常，记录完整堆栈并仅向调用方返回通用系统错误提示。
     *
     * @param request 当前 HTTP 请求
     * @param e       未预期的异常
     * @return 系统错误响应
     */
    @ExceptionHandler(Exception.class)
    public Response<Object> handleOtherException(HttpServletRequest request, Exception e) {
        log.error("请求处理异常 路径={}", request.getRequestURI(), e);
        return Response.fail(ResponseCodeEnum.SYSTEM_ERROR);
    }
}
