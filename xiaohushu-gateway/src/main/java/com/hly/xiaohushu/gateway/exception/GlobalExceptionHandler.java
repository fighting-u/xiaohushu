package com.hly.xiaohushu.gateway.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.gateway.enums.ResponseCodeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 网关全局异常处理器，统一封装为标准 Response JSON 格式并区分 401/403/500 状态码
 **/
@Component
// 优先级高于 Spring Boot 默认的 DefaultErrorWebExceptionHandler（@Order(-1)）
@Order(-2)
@Slf4j
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    /**
     * Jackson 序列化器，用于将统一响应对象写入响应体
     */
    @Resource
    private ObjectMapper objectMapper;

    /**
     * 捕获网关层未处理异常，按异常类型设置 HTTP 状态码并输出统一 JSON 响应体。
     *
     * @param exchange 当前 WebFlux 请求上下文
     * @param ex       捕获到的异常
     * @return 写入响应体的异步完成信号
     */
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        // 若上游过滤器将具体 Sa-Token 子类异常包了一层 SaTokenException，先解包获取真实异常类型
        Throwable target = (ex instanceof SaTokenException && ex.getCause() instanceof SaTokenException)
                ? ex.getCause()
                : ex;

        log.error("==> 全局异常捕获: ", target);

        Response<?> result;

        // 按 Sa-Token 具体异常细分 401（未认证）与 403（无权限）
        if (target instanceof NotLoginException) {
            // 未登录、Token 无效或已过期 -> 401
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            result = Response.fail(ResponseCodeEnum.UNAUTHORIZED);
        } else if (target instanceof NotRoleException || target instanceof NotPermissionException) {
            // 已登录但缺少所需角色或权限 -> 403
            response.setStatusCode(HttpStatus.FORBIDDEN);
            result = Response.fail(ResponseCodeEnum.FORBIDDEN);
        } else if (target instanceof SaTokenException) {
            // 其他 Sa-Token 鉴权异常兜底按 401 处理
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            result = Response.fail(ResponseCodeEnum.UNAUTHORIZED);
        } else {
            // 其他未知异常统一返回 500 系统繁忙
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            result = Response.fail(ResponseCodeEnum.SYSTEM_ERROR);
        }

        // 设置响应内容类型为 application/json
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // 将统一响应对象序列化为 JSON 字节流并写出
        return response.writeWith(Mono.fromSupplier(() -> {
            DataBufferFactory bufferFactory = response.bufferFactory();
            try {
                return bufferFactory.wrap(objectMapper.writeValueAsBytes(result));
            } catch (Exception e) {
                log.error("==> 响应体 JSON 序列化失败: ", e);
                return bufferFactory.wrap(new byte[0]);
            }
        }));
    }
}
