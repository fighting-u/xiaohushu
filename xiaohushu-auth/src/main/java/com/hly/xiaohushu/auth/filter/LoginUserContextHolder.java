package com.hly.xiaohushu.auth.filter;

import com.hly.framework.common.constant.GlobalConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 基于 ThreadLocal 的登录用户上下文工具类，用于在当前请求线程内传递和获取登录用户 ID
 **/
public class LoginUserContextHolder {

    /**
     * 保存当前请求线程的登录用户上下文，使用 Map 便于后续扩展其他上下文属性
     */
    private static final ThreadLocal<Map<String, Object>> LOGIN_USER_CONTEXT_THREAD_LOCAL =
            ThreadLocal.withInitial(HashMap::new);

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
