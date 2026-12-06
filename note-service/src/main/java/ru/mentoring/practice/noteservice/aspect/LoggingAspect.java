package ru.mentoring.practice.noteservice.aspect;

import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LoggingAspect {

    private final Tracer tracer;

    @Around("""
            @annotation(ru.mentoring.practice.noteservice.aspect.LogExecutionTime)
            || @within(ru.mentoring.practice.noteservice.aspect.LogExecutionTime)
            """)
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();

        try {
            return joinPoint.proceed();
        } finally {
            long duration = (System.nanoTime() - start) / 1_000_000;

            String traceId = tracer.currentSpan() != null
                    ? tracer.currentSpan().context().traceId()
                    : "N/A";

            log.info(
                    "{}.{} took {} ms, traceId={}",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    duration,
                    traceId
            );
        }
    }
}