package ru.mentoring.practice.gatewayservice.filter;

import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayLoggingFilter implements GlobalFilter {

    private final Tracer tracer;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return Mono.deferContextual(contextView -> {
            long start = System.nanoTime();

            var span = tracer.currentSpan();

            String traceId = span != null
                    ? span.context().traceId()
                    : "N/A";

            String method = exchange.getRequest()
                    .getMethod()
                    .name();

            String path = exchange.getRequest()
                    .getURI()
                    .getPath();

            return chain.filter(exchange)
                    .doFinally(signal -> {
                        long duration = (System.nanoTime() - start) / 1_000_000;

                        int status = exchange.getResponse()
                                .getStatusCode() != null
                                ? exchange.getResponse().getStatusCode().value()
                                : 0;

                        log.info(
                                "Request completed: method={}, path={}, status={}, duration={}ms, traceId={}",
                                method,
                                path,
                                status,
                                duration,
                                traceId
                        );
                    });
        });
    }
}