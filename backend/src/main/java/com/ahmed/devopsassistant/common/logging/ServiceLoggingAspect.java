package com.ahmed.devopsassistant.common.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Logs entry/exit and duration for every service-layer method.
 *
 * Deliberately logs only the method signature and timing — never argument
 * values or return values — since service methods handle passwords, tokens,
 * and other sensitive data. Anything worth logging in detail belongs in the
 * method itself with an explicit, deliberate log statement.
 */
@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    @Around("execution(* com.ahmed.devopsassistant.module..service..*(..))")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String signature = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            log.debug("{} completed in {}ms", signature, System.currentTimeMillis() - start);
            return result;
        } catch (Exception ex) {
            log.warn("{} failed after {}ms: {}", signature, System.currentTimeMillis() - start, ex.getMessage());
            throw ex;
        }
    }
}
