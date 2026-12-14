package com.artur_sres.multinova.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/** Single-instance protection; use a shared limiter at the proxy for multiple instances. */
public class AuthRateLimitFilter extends OncePerRequestFilter {
    private static final long WINDOW_NANOS = Duration.ofMinutes(15).toNanos();
    private static final int MAX_BUCKETS = 10000;
    private final Map<String, Bucket> buckets = new HashMap<>();
    private long lastCleanup = System.nanoTime();

    private static class Bucket {
        final long started;
        int count;
        Bucket(long started) { this.started = started; }
    }

    synchronized boolean allow(String address, String path, int limit, long now) {
        if (now - lastCleanup >= Duration.ofMinutes(1).toNanos()) {
            buckets.values().removeIf(bucket -> now - bucket.started >= WINDOW_NANOS);
            lastCleanup = now;
        }
        String key = address + "|" + path;
        Bucket bucket = buckets.get(key);
        if (bucket == null || now - bucket.started >= WINDOW_NANOS) {
            if (bucket == null && buckets.size() >= MAX_BUCKETS) return false;
            bucket = new Bucket(now);
            buckets.put(key, bucket);
        }
        if (bucket.count >= limit) return false;
        bucket.count++;
        return true;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String path = request.getServletPath();
        int limit = switch (path) {
            case "/auth/forgot-password" -> 5;
            case "/users" -> 10;
            case "/auth/login", "/auth/verify", "/auth/reset-password" -> 20;
            default -> 0;
        };
        if ("POST".equals(request.getMethod()) && limit > 0
                && !allow(request.getRemoteAddr(), path, limit, System.nanoTime())) {
            response.setStatus(429);
            response.setHeader("Retry-After", "900");
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"message\":\"Muitas tentativas. Aguarde alguns minutos e tente novamente.\",\"status\":429}");
            return;
        }
        chain.doFilter(request, response);
    }
}
