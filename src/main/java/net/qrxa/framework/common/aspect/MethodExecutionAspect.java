package net.qrxa.framework.common.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import net.qrxa.framework.common.utils.ServletUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * 方法执行监控切面
 * 记录方法的执行时间和相关信息
 */
@Slf4j
@Aspect
@Order(1)
@Component
public class MethodExecutionAspect {

    /**
     * 环绕通知，记录方法执行的开始、结束时间和耗时
     * 只拦截带有@RestController注解的controller包下的方法
     */
    @Around("@within(org.springframework.web.bind.annotation.RestController) && execution(* net.qrxa..controller..*.*(..))")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取请求路径
        HttpServletRequest request = ServletUtils.getRequest();
        String requestMethod = request.getMethod();
        String requestPath = request.getRequestURI();
        String requestInfo = String.format("%s %s", requestMethod, requestPath);
        
        // 记录方法开始执行
        long startTime = System.currentTimeMillis();
        log.info("{} 开始执行", requestInfo);
        
        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            
            // 记录方法执行完成
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            log.info("{} 执行完成 耗时: {}ms", requestInfo, executionTime);
            
            return result;
        } catch (Throwable e) {
            // 记录方法执行异常
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            log.error("{} 执行异常 耗时: {}ms 异常信息: {}", 
                    requestInfo,
                    executionTime,
                    e.getMessage());
            throw e;
        }
    }
} 