package com.example.ratelimiter.filter;

import com.example.ratelimiter.service.RateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final RateLimiterService limiter;

    public RateLimitFilter(RateLimiterService rateLimiterService) {
        this.limiter=rateLimiterService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return !request.getRequestURI().startsWith("/api");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String apiKey=request.getHeader("X-API-KEY");
        String clientId = (apiKey != null) ? "key:" + apiKey: "ip:"+request.getRemoteAddr();

        if (limiter.isAllowed(clientId)) {
            filterChain.doFilter(request, response);
        }
        else {
            response.setStatus(429);
            response.setHeader("Retry-After","1");
            response.getWriter().write("Too many requests");
        }
    }
}
