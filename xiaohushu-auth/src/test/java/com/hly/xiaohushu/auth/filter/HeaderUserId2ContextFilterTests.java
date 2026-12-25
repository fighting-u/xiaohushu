package com.hly.xiaohushu.auth.filter;

import com.alibaba.ttl.threadpool.TtlExecutors;
import com.hly.framework.biz.context.filter.HeaderUserId2ContextFilter;
import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.constant.GlobalConstants;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 验证 HeaderUserId2ContextFilter 与 TransmittableThreadLocal 上下文在同步及线程池异步场景下的传递与清理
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
     * 验证在 TTL 包装的线程池异步任务中，子线程能正确读取父线程设置的用户 ID。
     */
    @Test
    void testPropagatesUserIdToTtlThreadPool() throws Exception {
        ExecutorService executor = TtlExecutors.getTtlExecutorService(Executors.newSingleThreadExecutor());
        try {
            // 先预热线程池中的工作线程，确保不是新建线程继承而是真正通过 TTL 传递
            executor.submit(() -> null).get();

            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader(GlobalConstants.USER_ID, "10086");
            MockHttpServletResponse response = new MockHttpServletResponse();

            AtomicReference<Long> asyncUserId = new AtomicReference<>();
            FilterChain chain = (req, res) -> {
                try {
                    asyncUserId.set(executor.submit(LoginUserContextHolder::getUserId).get());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            };

            filter.doFilter(request, response, chain);

            assertThat(asyncUserId.get()).isEqualTo(10086L);
            assertThat(LoginUserContextHolder.getUserId()).isNull();
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * 验证下游抛出异常时，finally 块仍能确保清理上下文。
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
