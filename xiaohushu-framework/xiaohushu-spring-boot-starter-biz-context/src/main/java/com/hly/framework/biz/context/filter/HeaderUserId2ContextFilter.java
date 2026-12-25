package com.hly.framework.biz.context.filter;

import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.constant.GlobalConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 提取网关透传的 userId 请求头并写入 TTL 上下文，请求结束后自动清理
 **/
@Slf4j
public class HeaderUserId2ContextFilter extends OncePerRequestFilter {

    /**
     * 拦截每次请求，提取 userId 请求头写入 LoginUserContextHolder，并在 finally 中清理。
     *
     * @param request  HTTP 请求对象
     * @param response HTTP 响应对象
     * @param chain    Servlet 过滤器链
     * @throws ServletException Servlet 处理异常
     * @throws IOException      IO 异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // 从请求头中获取网关透传的用户 ID
        String userId = request.getHeader(GlobalConstants.USER_ID);
        log.info("## HeaderUserId2ContextFilter, 用户 ID: {}", userId);

        // 若请求头中无用户 ID（如匿名接口），直接放行
        if (StringUtils.isBlank(userId)) {
            chain.doFilter(request, response);
            return;
        }

        // 将用户 ID 写入当前线程上下文，供后续业务层及异步任务读取
        log.info("===== 设置 userId 到 ThreadLocal 中，用户 ID: {}", userId);
        LoginUserContextHolder.setUserId(userId);

        try {
            chain.doFilter(request, response);
        } finally {
            // 请求结束后务必清理上下文，防止线程池复用造成内存泄漏或用户信息串号
            LoginUserContextHolder.remove();
            log.info("===== 删除 ThreadLocal，userId: {}", userId);
        }
    }
}
