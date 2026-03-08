package com.xg.common.aop.aspect;

import com.xg.common.log.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

/**
 * 接口请求日志切面（自动对所有 Controller 方法生效）
 *
 * <p>记录内容：
 * <ul>
 *   <li>请求 URL、HTTP 方法、客户端 IP</li>
 *   <li>目标方法全限定名、入参</li>
 *   <li>方法执行耗时（毫秒）</li>
 *   <li>返回值（如有异常则记录异常信息）</li>
 * </ul>
 *
 * <p>引入 common-aop 依赖后自动生效，无需额外配置。
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    @Pointcut("execution(* com.xg.*.controller..*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取请求信息
        String url = "";
        String method = "";
        String ip = "";
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            url = request.getRequestURI();
            method = request.getMethod();
            ip = getClientIp(request);
        }

        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String args = Arrays.toString(joinPoint.getArgs());

        log.info("[{}] --> {} {} | {}.{}() | args={}", 
                TraceIdUtil.get(), method, url, className, methodName, args);

        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("[{}] <-- {}.{}() | 耗时={}ms", 
                    TraceIdUtil.get(), className, methodName, elapsed);
            return result;
        } catch (Throwable e) {
            long elapsed = System.currentTimeMillis() - startTime;
            log.error("[{}] <-- {}.{}() | 耗时={}ms | 异常={}", 
                    TraceIdUtil.get(), className, methodName, elapsed, e.getMessage(), e);
            throw e;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
