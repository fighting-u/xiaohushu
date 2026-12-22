package com.hly.framework.biz.operationlog.aspect;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 标记需要记录入参、出参和耗时的接口，避免用于含敏感数据的接口。
 **/
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiOperationLog {

    /**
     * 指定接口的功能描述。
     *
     * @return 日志中显示的接口描述
     */
    String description() default "";
}
