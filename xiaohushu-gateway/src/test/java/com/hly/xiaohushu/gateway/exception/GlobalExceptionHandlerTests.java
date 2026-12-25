package com.hly.xiaohushu.gateway.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.exception.SaTokenException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hly.xiaohushu.gateway.enums.ResponseCodeEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 验证网关全局异常处理器对 401、403、500 及嵌套 SaTokenException 的统一响应格式
 **/
class GlobalExceptionHandlerTests {

    /**
     * 待测全局异常处理器
     */
    private GlobalExceptionHandler handler;

    /**
     * 用于解析输出 JSON 的 ObjectMapper
     */
    private ObjectMapper objectMapper;

    /**
     * 每个测试前初始化异常处理器和序列化器。
     */
    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        handler = new GlobalExceptionHandler();
        ReflectionTestUtils.setField(handler, "objectMapper", objectMapper);
    }

    /**
     * 验证未登录异常返回 HTTP 401 和 UNAUTHORIZED 标准响应体。
     */
    @Test
    void testHandleNotLoginException() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/auth/user/logout"));
        NotLoginException ex = NotLoginException.newInstance("login", NotLoginException.NOT_TOKEN, "未能读取到有效 token", null);

        handler.handle(exchange, ex).block();

        assertResponse(exchange, HttpStatus.UNAUTHORIZED, ResponseCodeEnum.UNAUTHORIZED);
    }

    /**
     * 验证缺少角色异常返回 HTTP 403 和 FORBIDDEN 标准响应体。
     */
    @Test
    void testHandleNotRoleException() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/auth/user/logout"));
        NotRoleException ex = new NotRoleException("admin", "login");

        handler.handle(exchange, ex).block();

        assertResponse(exchange, HttpStatus.FORBIDDEN, ResponseCodeEnum.FORBIDDEN);
    }

    /**
     * 验证缺少权限异常（即使被 SaTokenException 包装）仍返回 HTTP 403 和 FORBIDDEN 标准响应体。
     */
    @Test
    void testHandleWrappedNotPermissionException() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/note/publish"));
        SaTokenException wrapped = new SaTokenException(new NotPermissionException("app:note:publish", "login"));

        handler.handle(exchange, wrapped).block();

        assertResponse(exchange, HttpStatus.FORBIDDEN, ResponseCodeEnum.FORBIDDEN);
    }

    /**
     * 验证未知系统异常返回 HTTP 500 和 SYSTEM_ERROR 标准响应体。
     */
    @Test
    void testHandleUnknownException() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/auth/test"));

        handler.handle(exchange, new RuntimeException("boom")).block();

        assertResponse(exchange, HttpStatus.INTERNAL_SERVER_ERROR, ResponseCodeEnum.SYSTEM_ERROR);
    }

    /**
     * 校验响应状态码、Content-Type 与标准 Response JSON 结构。
     *
     * @param exchange     模拟请求上下文
     * @param expectedHttp 期望 HTTP 状态码
     * @param expectedCode 期望业务错误码枚举
     * @throws Exception JSON 解析失败时抛出
     */
    private void assertResponse(MockServerWebExchange exchange, HttpStatus expectedHttp, ResponseCodeEnum expectedCode) throws Exception {
        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(expectedHttp);
        assertThat(exchange.getResponse().getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);

        String body = exchange.getResponse().getBodyAsString().block();
        JsonNode json = objectMapper.readTree(body);
        assertThat(json.get("success").asBoolean()).isFalse();
        assertThat(json.get("errorCode").asText()).isEqualTo(expectedCode.getErrorCode());
        assertThat(json.get("message").asText()).isEqualTo(expectedCode.getErrorMessage());
        assertThat(json.get("data").isNull()).isTrue();
    }
}
