package ru.mentoring.practice.noteservice.aspect;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ru.mentoring.practice.noteservice.config.RequestId;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LoggingAspect {

    private final RequestId requestId;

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

            log.info(
                    "{}.{} took {} ms, requestId={}",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    duration,
                    requestId.getId()
            );
        }
    }
}