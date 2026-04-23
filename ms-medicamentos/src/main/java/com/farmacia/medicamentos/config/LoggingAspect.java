package com.farmacia.medicamentos.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.farmacia.medicamentos.controller..*(..)) || execution(* com.farmacia.medicamentos.service..*(..))")
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String signature = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.info("Inicio de flujo [{}]", signature);

        try {
            Object result = joinPoint.proceed();
            log.info("Fin de flujo [{}] en {} ms", signature, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            log.error("Error en flujo [{}] tras {} ms: {}", signature, System.currentTimeMillis() - start, ex.getMessage());
            throw ex;
        }
    }
}
