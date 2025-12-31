package org.bytefly.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.bytefly.result.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 全局Controller切面编程，用于记录前端执行了哪个方法和传递的参数
 *
 * @author Siborne
 */
@Aspect
@Component
@Slf4j
public class GlobalLoggingAspect {

    // 匹配所有Controller包下的公共方法
    @Pointcut("execution(public * org.bytefly.controller..*.*(..))")
    public void controllerMethods() {
    }

    // 前置通知：记录方法调用信息
    @Before("controllerMethods()")
    public void logBefore(JoinPoint joinPoint) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        log.info("===== 请求开始 =====");
        log.info("URL: {}", request.getRequestURL());
        log.info("HTTP方法: {}", request.getMethod());
        log.info("类方法: {}.{}", method.getDeclaringClass().getName(), method.getName());
        log.info("请求参数: {}", Arrays.toString(joinPoint.getArgs()));
    }

    // 环绕通知：记录方法执行时间
    @Around("controllerMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long endTime = System.currentTimeMillis();

        log.info("===== 方法执行耗时: {}ms =====", endTime - startTime);
        return result;
    }

    // 异常通知：记录异常信息
    @AfterThrowing(pointcut = "controllerMethods()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        log.error("异常发生于: {}.{}", method.getDeclaringClass().getName(), method.getName());
        log.error("异常信息: {}", ex.getMessage());
    }

    // 后置通知：请求结束
    @AfterReturning(pointcut = "controllerMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("===== 请求结束 =====");
        if (result != null) {
            Result res = (Result) result;
            if (res.getData().toString().length() >= 200) {
                String info = "{" + res.getCode() + "," +
                        res.getMsg() + "," +
                        res.getData().toString().substring(0, 200) + "...[hasMore]" + "," +
                        res.getExtra() + "," +
                        res.getTimestamp() + "}";
                log.info("返回结果: {}", info);
            } else {
                log.info("返回结果: {}", res);
            }
        }

    }
}