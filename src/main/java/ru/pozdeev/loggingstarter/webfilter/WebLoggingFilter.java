package ru.pozdeev.loggingstarter.webfilter;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Order(Ordered.HIGHEST_PRECEDENCE)
public class WebLoggingFilter extends HttpFilter {

    private static final Logger log = LoggerFactory.getLogger(WebLoggingFilter.class);
    private static final String MASKED_REQUEST_BODY_ATTRIBUTE = "maskedRequestBody";
    private static final String MASKED_RESPONSE_BODY_ATTRIBUTE = "maskedResponseBody";

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        var requestWrapper = new ContentCachingRequestWrapper(request);
        var responseWrapper = new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);

        } finally {
            logRequest(requestWrapper);
            logResponse(requestWrapper, responseWrapper, startTime);
            responseWrapper.copyBodyToResponse();
        }
    }

    private void logRequest(ContentCachingRequestWrapper request) {
        String method = request.getMethod();
        String uri = request.getRequestURI() + formatQueryString(request);
        String headers = inlineRequestHeaders(request);

        String bodyLog = getMaskedOrOriginalBody(request, MASKED_REQUEST_BODY_ATTRIBUTE,
                () -> new String(request.getContentAsByteArray(), StandardCharsets.UTF_8));

        log.info("Request: {} {} {} {}", method, uri, headers, bodyLog);
    }

    private void logResponse(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, long startTime) {
        String method = request.getMethod();
        String uri = request.getRequestURI() + formatQueryString(request);
        String headers = inlineResponseHeaders(response);
        long duration = System.currentTimeMillis() - startTime;

        String bodyLog = getMaskedOrOriginalBody(request, MASKED_RESPONSE_BODY_ATTRIBUTE,
                () -> getString(response));

        log.info("Response: {} {} {} {} ({}ms)", method, uri, headers, bodyLog, duration);
    }
    private static String getString(ContentCachingResponseWrapper response) {
        try {
            return new String(response.getContentAsByteArray(), response.getCharacterEncoding());
        } catch (UnsupportedEncodingException e) {
            return response.getCharacterEncoding();
        }
    }

    private String getMaskedOrOriginalBody(HttpServletRequest request, String attributeName, Supplier<String> originalBodySupplier) {
        Object maskedBody = request.getAttribute(attributeName);
        if (maskedBody != null) {
            return (String) maskedBody;
        }
        return originalBodySupplier.get();
    }

    private String inlineRequestHeaders(HttpServletRequest request) {
        return Collections.list(request.getHeaderNames()).stream()
                .collect(Collectors.toMap(key -> key, request::getHeader))
                .entrySet().stream()
                .map(entry -> entry.getKey() + "=" + mask(entry.getValue()))
                .collect(Collectors.joining(",", "headers={", "}"));
    }

    private String inlineResponseHeaders(HttpServletResponse response) {
        return response.getHeaderNames().stream()
                .collect(Collectors.toMap(key -> key, response::getHeader))
                .entrySet().stream()
                .map(entry -> entry.getKey() + "=" + mask(entry.getValue()))
                .collect(Collectors.joining(",", "headers={", "}"));
    }

    private String formatQueryString(HttpServletRequest request) {
        return Optional.ofNullable(request.getQueryString())
                .map(qs -> "?" + qs)
                .orElse("");
    }

    private String mask(String value) {
        if (value == null || value.length() <= 2) return value;
        int mid = value.length() / 2;
        return value.charAt(0) + "*".repeat(mid - 1)
                + value.charAt(mid)
                + "*".repeat(value.length() - mid - 2)
                + value.charAt(value.length() - 1);
    }
}
