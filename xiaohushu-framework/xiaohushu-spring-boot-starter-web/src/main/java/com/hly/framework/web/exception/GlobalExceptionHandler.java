package com.hly.framework.web.exception;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.StringUtils;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;
import java.util.StringJoiner;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 公共 Servlet 全局异常处理器，将控制器异常转换为带服务错误码前缀的统一失败响应
 **/
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /**
     * 默认服务错误码前缀（当未配置应用名与服务编码时使用）。
     */
    public static final String DEFAULT_SERVICE_CODE = "SYS";

    /**
     * 系统异常通用提示信息。
     */
    public static final String SYSTEM_ERROR_MESSAGE = "出错啦，后台小哥正在努力修复中...";

    /**
     * 参数异常通用提示信息。
     */
    public static final String PARAM_NOT_VALID_MESSAGE = "参数错误";

    /**
     * 当前微服务的系统错误码（格式如 AUTH-10000、OSS-10000）。
     */
    private final String systemErrorCode;

    /**
     * 当前微服务的参数错误码（格式如 AUTH-10001、OSS-10001）。
     */
    private final String paramNotValidErrorCode;

    /**
     * 使用默认前缀构造全局异常处理器。
     */
    public GlobalExceptionHandler() {
        this(DEFAULT_SERVICE_CODE);
    }

    /**
     * 使用指定的服务编码前缀构造全局异常处理器。
     *
     * @param serviceCode 服务错误码前缀（如 AUTH、OSS）
     */
    public GlobalExceptionHandler(String serviceCode) {
        // 统一转为大写，未传入有效前缀时回退为 SYS
        String normalizedPrefix = StringUtils.hasText(serviceCode)
                ? serviceCode.trim().toUpperCase(Locale.ROOT)
                : DEFAULT_SERVICE_CODE;
        this.systemErrorCode = normalizedPrefix + "-10000";
        this.paramNotValidErrorCode = normalizedPrefix + "-10001";
    }

    /**
     * 捕获自定义业务异常，保留业务异常本身定义的错误码和提示信息。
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
        StringJoiner messages = new StringJoiner("；").setEmptyValue(PARAM_NOT_VALID_MESSAGE);
        // 同时处理字段级和对象级校验，避免在响应和日志中拼接密码、验证码等原始值
        for (var error : e.getBindingResult().getAllErrors()) {
            String prefix = error instanceof FieldError field ? field.getField() + " " : "";
            messages.add(prefix + (error.getDefaultMessage() == null ? PARAM_NOT_VALID_MESSAGE : error.getDefaultMessage()));
        }
        log.warn("参数校验失败 路径={} 错误码={} 提示={}", request.getRequestURI(), paramNotValidErrorCode, messages);
        return Response.fail(paramNotValidErrorCode, messages.toString());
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
        String errorMessage = StringUtils.hasText(e.getMessage()) ? e.getMessage() : PARAM_NOT_VALID_MESSAGE;
        log.warn("参数校验失败 路径={} 错误码={} 提示={}", request.getRequestURI(), paramNotValidErrorCode, errorMessage);
        return Response.fail(paramNotValidErrorCode, errorMessage);
    }

    /**
     * 处理请求体缺失或 JSON 格式解析失败异常。
     *
     * @param request 当前 HTTP 请求
     * @return 参数错误响应
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Response<Object> handleUnreadableBody(HttpServletRequest request) {
        log.warn("请求体解析失败 路径={} 错误码={}", request.getRequestURI(), paramNotValidErrorCode);
        return Response.fail(paramNotValidErrorCode, PARAM_NOT_VALID_MESSAGE);
    }

    /**
     * 记录未预期的异常堆栈，仅向调用方返回通用系统错误提示。
     *
     * @param request 当前 HTTP 请求
     * @param e       未预期的异常
     * @return 系统错误响应
     */
    @ExceptionHandler(Exception.class)
    public Response<Object> handleOtherException(HttpServletRequest request, Exception e) {
        log.error("请求处理异常 路径={} 错误码={}", request.getRequestURI(), systemErrorCode, e);
        return Response.fail(systemErrorCode, SYSTEM_ERROR_MESSAGE);
    }
}
