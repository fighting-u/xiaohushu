package com.hly.framework.biz.context.interceptor;

import com.hly.framework.biz.context.holder.LoginUserContextHolder;
import com.hly.framework.common.constant.GlobalConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-26
 * @description: Feign 请求拦截器，在微服务间 RPC 调用时透传当前登录用户的 userId 请求头。
 **/
@Slf4j
public class FeignRequestInterceptor implements RequestInterceptor {

    /**
     * 在 Feign 发出请求前，将当前线程上下文中的 userId 写入请求头，供下游服务上下文过滤器解析。
     *
     * @param requestTemplate Feign 请求模板
     */
    @Override
    public void apply(RequestTemplate requestTemplate) {
        // 获取当前上下文中的用户 ID
        Long userId = LoginUserContextHolder.getUserId();

        // 若不为空，则添加到请求头中透传给下游服务
        if (Objects.nonNull(userId)) {
            requestTemplate.header(GlobalConstants.USER_ID, String.valueOf(userId));
            log.info("########## feign 请求设置请求头 userId: {}", userId);
        }
    }
}
