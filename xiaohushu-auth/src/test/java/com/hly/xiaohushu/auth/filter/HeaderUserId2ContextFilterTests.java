package com.hly.xiaohushu.auth.filter;

import com.hly.framework.common.constant.GlobalConstants;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 验证 HeaderUserId2ContextFilter 对 ThreadLocal 用户上下文的注入与清理行为
 **/
class HeaderUserId2ContextFilterTests {

    /**
     * 待测请求头用户 ID 上下文过滤器
     */
    private final HeaderUserId2ContextFilter filter = new HeaderUserId2ContextFilter();

    /**
     * 兜底清理当前线程上下文，避免测试间互相污染。
     */
    @AfterEach
    void tearDown() {
        LoginUserContextHolder.remove();
    }

    /**
     * 验证携带 userId 请求头时，下游业务能读取到 Long 类型用户 ID，且请求结束后自动清理。
     */
    @Test
    void testSetsAndClearsUserIdInContext() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(GlobalConstants.USER_ID, "10001");
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<Long> capturedUserId = new AtomicReference<>();
        FilterChain chain = (req, res) -> capturedUserId.set(LoginUserContextHolder.getUserId());

        filter.doFilter(request, response, chain);

        assertThat(capturedUserId.get()).isEqualTo(10001L);
        assertThat(LoginUserContextHolder.getUserId()).isNull();
    }

    /**
     * 验证下游抛出异常时，finally 块仍能确保清理 ThreadLocal 上下文。
     */
    @Test
    void testClearsContextEvenWhenDownstreamThrows() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(GlobalConstants.USER_ID, "10002");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain failingChain = (req, res) -> {
            assertThat(LoginUserContextHolder.getUserId()).isEqualTo(10002L);
            throw new IllegalStateException("downstream failure");
        };

        assertThatThrownBy(() -> filter.doFilter(request, response, failingChain))
                .isInstanceOf(IllegalStateException.class);
        assertThat(LoginUserContextHolder.getUserId()).isNull();
    }

    /**
     * 验证未携带 userId 请求头时直接放行，上下文中用户 ID 为 null。
     */
    @Test
    void testSkipsContextWhenHeaderMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        AtomicReference<Long> capturedUserId = new AtomicReference<>(999L);
        FilterChain chain = (req, res) -> capturedUserId.set(LoginUserContextHolder.getUserId());

        filter.doFilter(request, response, chain);

        assertThat(capturedUserId.get()).isNull();
    }
}
