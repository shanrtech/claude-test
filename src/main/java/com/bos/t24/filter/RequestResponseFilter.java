package com.bos.t24.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RequestResponseFilter extends OncePerRequestFilter {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        long start = System.nanoTime();

        log.info("Request started [{} {}] at {} ms",
                request.getMethod(),
                request.getRequestURI(),
                FORMATTER.format(LocalDateTime.now()));

        try {
            String sourceId = request.getHeader("x-source-id");
            String requestId = request.getHeader("x-request-id");
            String correlationId = request.getHeader("x-correlation-id");

            MDC.put("correlationId", correlationId);
            MDC.put("requestId", requestId);
            MDC.put("sourceId", sourceId);

            filterChain.doFilter(request, response);

        } finally {
            MDC.clear();

            long end = System.nanoTime();
            long durationMs = TimeUnit.NANOSECONDS.toMillis(end - start);

            log.info("Request [{} {}] dispatch init completed in {} ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    durationMs);
        }
    }
}
