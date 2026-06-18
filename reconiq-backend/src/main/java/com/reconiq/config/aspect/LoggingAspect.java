package com.reconiq.config.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Centralized logging with distributed tracing support
 * Adds correlation IDs for request tracking
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    private static final String CORRELATION_ID_KEY = "correlationId";
    private static final String TRANSACTION_ID_KEY = "transactionId";

    @Pointcut("within(com.reconiq.adapters.input.rest.controller..*)")
    public void controllerMethods() {}

    @Pointcut("within(com.reconiq.application.usecase..*)")
    public void useCaseMethods() {}

    @Pointcut("within(com.reconiq.domain.service..*)")
    public void domainServiceMethods() {}

    @Around("controllerMethods()")
    public Object logControllerMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        // Generate correlation ID for request tracking
        String correlationId = generateCorrelationId();
        MDC.put(CORRELATION_ID_KEY, correlationId);

        String methodName = joinPoint.getSignature().toShortString();

        log.info("[REST] → {} started", methodName);
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.info("[REST] ← {} completed in {}ms", methodName, duration);
            return result;
        } catch (Exception e) {
            log.error("[REST] ✗ {} failed: {}", methodName, e.getMessage(), e);
            throw e;
        } finally {
            MDC.remove(CORRELATION_ID_KEY);
        }
    }

    @Around("useCaseMethods()")
    public Object logUseCaseMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();

        log.debug("[USE CASE] → {} started", methodName);
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.debug("[USE CASE] ← {} completed in {}ms", methodName, duration);
            return result;
        } catch (Exception e) {
            log.error("[USE CASE] ✗ {} failed: {}", methodName, e.getMessage());
            throw e;
        }
    }

    @Around("domainServiceMethods()")
    public Object logDomainServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        log.trace("[DOMAIN] → {} executing", methodName);

        try {
            Object result = joinPoint.proceed();
            log.trace("[DOMAIN] ← {} completed", methodName);
            return result;
        } catch (Exception e) {
            log.error("[DOMAIN] ✗ {} threw exception: {}", methodName, e.getMessage());
            throw e;
        }
    }

    private String generateCorrelationId() {
        return UUID.randomUUID().toString();
    }
}