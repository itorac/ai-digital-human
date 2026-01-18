package com.ai.digital.common.interceptor;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.MDC;
import org.springframework.core.io.InputStreamSource;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.io.FileInputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class LogTraceAspect {


    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object doAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        List<Object> args = Arrays.stream(joinPoint.getArgs()).filter(s -> !(s instanceof ServletResponse) && !(s instanceof ServletRequest)
                && !(s instanceof InputStreamSource) && !(s instanceof FileInputStream)).collect(Collectors.toList());
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = Objects.requireNonNull(attributes).getRequest();
        log.info("请求地址:{}", request.getRequestURI());
        log.info("请求参数:{}", JSON.toJSONString(args));
        Object result = joinPoint.proceed();
        log.info("本次请求执行时间:{}", (System.currentTimeMillis() - startTime) + "ms");
        return result;
    }


    @Pointcut("@annotation(org.springframework.scheduling.annotation.Async)")
    public void logAsyncPointCut() {
    }

    @Around("logAsyncPointCut()")
    public Object aroundAsync(ProceedingJoinPoint point) throws Throwable {
        return logMdc(point);
    }


    private Object logMdc(ProceedingJoinPoint joinPoint) throws Throwable {
        String traceId = MDC.get("traceId");
        if (StrUtil.isEmpty(traceId) ) {
            traceId = IdUtil.fastSimpleUUID();
            MDC.put("traceId", traceId);
        }
        Object result = joinPoint.proceed();
        MDC.remove("traceId");
        return result;
    }


}
