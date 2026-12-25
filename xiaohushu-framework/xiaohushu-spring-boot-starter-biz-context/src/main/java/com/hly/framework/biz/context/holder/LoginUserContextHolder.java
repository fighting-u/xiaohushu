package com.hly.framework.biz.context.holder;

import com.alibaba.ttl.TransmittableThreadLocal;
import com.hly.framework.common.constant.GlobalConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 基于阿里 TransmittableThreadLocal 的登录用户上下文工具类，支持在当前线程及异步线程池中传递用户 ID
 **/
public class LoginUserContextHolder {

    /**
     * 保存当前请求线程的登录用户上下文；使用 TTL 并在跨线程传递时浅拷贝 Map，避免父子线程并发修改同一 Map
     */
    private static final ThreadLocal<Map<String, Object>> LOGIN_USER_CONTEXT_THREAD_LOCAL =
            new TransmittableThreadLocal<>() {
                @Override
                protected Map<String, Object> initialValue() {
                    return new HashMap<>();
                }

                @Override
                public Map<String, Object> copy(Map<String, Object> parentValue) {
                    return Objects.isNull(parentValue) ? null : new HashMap<>(parentValue);
                }
            };

    /**
     * 向当前线程上下文写入登录用户 ID。
     *
     * @param value 登录用户 ID
     */
    public static void setUserId(Object value) {
        LOGIN_USER_CONTEXT_THREAD_LOCAL.get().put(GlobalConstants.USER_ID, value);
    }

    /**
     * 从当前线程上下文获取登录用户 ID。
     *
     * @return 登录用户 ID，不存在时返回 null
     */
    public static Long getUserId() {
        Object value = LOGIN_USER_CONTEXT_THREAD_LOCAL.get().get(GlobalConstants.USER_ID);
        if (Objects.isNull(value)) {
            return null;
        }
        return Long.valueOf(value.toString());
    }

    /**
     * 清理当前线程上下文，防止线程池复用导致的内存泄漏与数据串号。
     */
    public static void remove() {
        LOGIN_USER_CONTEXT_THREAD_LOCAL.remove();
    }
}
