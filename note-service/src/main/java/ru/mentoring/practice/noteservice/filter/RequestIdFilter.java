package ru.mentoring.practice.noteservice.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.mentoring.practice.noteservice.config.RequestId;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RequestIdFilter extends OncePerRequestFilter {

    private final RequestId requestId;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            MDC.put("requestId", requestId.getId());

            response.setHeader("X-Request-Id", requestId.getId());

            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("requestId");
        }
    }
}