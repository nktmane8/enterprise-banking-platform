package com.enterprisebanking.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SecurityHeadersInterceptor implements HandlerInterceptor {
    private static final Logger LOG =
            LoggerFactory.getLogger(SecurityHeadersInterceptor.class);
    private static final String START_TIME_ATTRIBUTE =
            SecurityHeadersInterceptor.class.getName() + ".startTime";

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) {
        request.setAttribute(START_TIME_ATTRIBUTE, System.nanoTime());
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'");
        response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception) {
        Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        long durationMillis = startTime == null
                ? 0
                : (System.nanoTime() - startTime) / 1_000_000;
        LOG.info(
                "http_request method={} path={} status={} durationMs={} correlationId={}",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                durationMillis,
                MDC.get(CorrelationIdFilter.CORRELATION_ID_MDC_KEY));
    }
}
