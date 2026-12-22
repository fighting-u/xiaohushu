package com.hly.framework.biz.operationlog.aspect;

import com.hly.framework.common.util.JsonUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 记录带有 @ApiOperationLog 注解的接口调用及执行耗时。
 **/
@Aspect
public class ApiOperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(ApiOperationLogAspect.class);

    /**
     * 在接口执行前记录入参，执行后记录耗时和返回值或异常类型。
     *
     * @param joinPoint 当前接口调用
     * @param operationLog 接口上的日志注解
     * @return 接口原始返回值
     * @throws Throwable 接口执行失败时原样抛出异常
     */
    @Around(value = "@annotation(operationLog)", argNames = "joinPoint,operationLog")
    public Object doAround(ProceedingJoinPoint joinPoint, ApiOperationLog operationLog) throws Throwable {
        if (!log.isInfoEnabled()) {
            return joinPoint.proceed();
        }

        String description = operationLog.description();
        String method = joinPoint.getSignature().toShortString();
        log.info("请求开始 [{}] 方法={} 入参={}", description, method, toLogJson(joinPoint.getArgs()));

        long start = System.nanoTime();
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable ex) {
            log.warn("请求失败 [{}] 方法={} 耗时={}ms 异常={}", description, method,
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start), ex.getClass().getName());
            throw ex;
        }

        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        log.info("请求结束 [{}] 方法={} 耗时={}ms 出参={}", description, method, elapsed, toLogJson(result));
        return result;
    }

    /**
     * 将日志参数转换为 JSON，避免序列化异常中断接口调用。
     *
     * @param value 接口入参或返回值
     * @return JSON 字符串或序列化失败提示
     */
    private String toLogJson(Object value) {
        try {
            return JsonUtils.toJsonString(value);
        } catch (RuntimeException ex) {
            return "[JSON 序列化失败]";
        }
    }
}
