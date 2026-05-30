package com.ander.baseframework.logging.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class AccessLogFilter extends OncePerRequestFilter {

    private static final SensitiveDataMasker MASKER = new SensitiveDataMasker();

    private final boolean includeRequestBody;
    private final int requestBodyMaxLength;

    public AccessLogFilter(
            @Value("${base-framework.access-log.include-request-body:false}") boolean includeRequestBody,
            @Value("${base-framework.access-log.request-body-max-length:1024}") int requestBodyMaxLength) {
        this.includeRequestBody = includeRequestBody;
        this.requestBodyMaxLength = requestBodyMaxLength;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (!(request instanceof ContentCachingRequestWrapper)) {
            request = new ContentCachingRequestWrapper(request, requestBodyMaxLength);
        }
        if (!(response instanceof ContentCachingResponseWrapper)) {
            response = new ContentCachingResponseWrapper(response);
        }

        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            logAccess((HttpServletRequest) request, (HttpServletResponse) response, duration);
            if (response instanceof ContentCachingResponseWrapper wrapper) {
                wrapper.copyBodyToResponse();
            }
        }
    }

    private void logAccess(HttpServletRequest request, HttpServletResponse response, long duration) {
        int status = response.getStatus();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String path = query != null ? uri + "?" + query : uri;

        if (log.isDebugEnabled() && includeRequestBody && shouldLogBody(request)) {
            String body = extractBody((ContentCachingRequestWrapper) request);
            log.debug("ACCESS {} {} -> {} [{}ms] body={}", method, path, status, duration, MASKER.mask(body));
        } else {
            log.info("ACCESS {} {} -> {} [{}ms]", method, path, status, duration);
        }
    }

    private boolean shouldLogBody(HttpServletRequest request) {
        String contentType = request.getContentType();
        if (contentType == null) {
            return false;
        }
        // Only log JSON and text/plain bodies
        if (contentType.startsWith("application/json")
                || contentType.startsWith("application/") && contentType.contains("+json")
                || contentType.startsWith("text/plain")) {
            // Never log login request bodies regardless of content type
            String uri = request.getRequestURI();
            return !uri.contains("/api/auth/login");
        }
        return false;
    }

    private String extractBody(ContentCachingRequestWrapper request) {
        byte[] content = request.getContentAsByteArray();
        if (content.length > 0) {
            return new String(content);
        }
        return "";
    }
}
