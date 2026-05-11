package com.ander.baseframework.logging.aspect;

import com.ander.baseframework.logging.annotation.OperationLog;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Pointcut("@annotation(operationLog)")
    public void operationLogPointcut(OperationLog operationLog) {}

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.nanoTime();
        String module = operationLog.module();
        String operation = operationLog.operation();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            log.info("OperationLog [{}.{}] module={} operation={} duration={}ms result=success",
                    className, methodName, module, operation, elapsedMs);
            return result;
        } catch (Throwable ex) {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            log.warn("OperationLog [{}.{}] module={} operation={} duration={}ms result=failure",
                    className, methodName, module, operation, elapsedMs);
            throw ex;
        }
    }
}
