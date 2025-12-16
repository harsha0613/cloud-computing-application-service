package com.ecommerce.applicationservice.security;

import feign.Logger;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Component
@Slf4j
public class ApiLoggingFilter extends OncePerRequestFilter {

//    private static final Logger log = (Logger) LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        long start = System.currentTimeMillis();

        ContentCachingRequestWrapper req = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper res = new ContentCachingResponseWrapper(response);

        filterChain.doFilter(req, res);

        long duration = System.currentTimeMillis() - start;

        String requestBody = new String(req.getContentAsByteArray());
        String responseBody = new String(res.getContentAsByteArray());

        log.info("""
                ===============================
                ▶️ API REQUEST
                Method: {}
                Endpoint: {}
                Query: {}
                Body: {}

                ⬅️ API RESPONSE
                Status: {}
                TimeTaken: {} ms
                Body: {}
                ==============================
                """,
                request.getMethod(),
                request.getRequestURI(),
                request.getQueryString(),
                requestBody,
                res.getStatus(),
                duration,
                responseBody
        );

        res.copyBodyToResponse();
    }
}
