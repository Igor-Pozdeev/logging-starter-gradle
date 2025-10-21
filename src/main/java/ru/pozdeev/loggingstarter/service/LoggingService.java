package ru.pozdeev.loggingstarter.service;

import feign.Request;
import feign.Response;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.pozdeev.loggingstarter.dto.RequestDirection;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LoggingService {

    private static final Logger log = LoggerFactory.getLogger(LoggingService.class);

    public void logRequest(HttpServletRequest request) {
        String method = request.getMethod();
        String requestURI = request.getRequestURI() + formatQueryString(request);
        String headers = inlineRequestHeaders(request);

        log.info("Запрос: {} {} {} {}", RequestDirection.OUT, method, requestURI, headers);
    }
    public void logResponse(HttpServletRequest request, HttpServletResponse response, String responseBody) {
        String method = request.getMethod();
        String requestURI = request.getRequestURI() + formatQueryString(request);
        String headers = inlineResponseHeaders(response);

        log.info("Ответ: {} {} {} {} {} body={}", RequestDirection.IN, method, requestURI, response.getStatus(), headers, responseBody);
    }

    public void logFeignRequest(Request request) {
        String method = request.httpMethod().name();
        String requestURI = request.url();
        String headers = inlineHeaders(request.headers());
        String body = new String(request.body(), StandardCharsets.UTF_8);

        log.info("Запрос: {} {} {} {} body={}", RequestDirection.OUT, method, requestURI, headers, body);
    }
    public void logFeignResponse(Response response, String responseBody) {
        String url = response.request().url();
        String method = response.request().httpMethod().name();
        String headers = inlineHeaders(response.headers());
        int status = response.status();

        log.info("Ответ: {} {} {} {} {} body={}", RequestDirection.IN, method, url, status, headers, responseBody);
    }

    private String inlineRequestHeaders(HttpServletRequest request) {
        Map<String, Collection<String>> headersMap = Collections.list(request.getHeaderNames()).stream()
                .collect(Collectors.toMap(it -> it, headerName -> Collections.list(request.getHeaders(headerName))));
        return inlineHeaders(headersMap);
    }

    private String inlineResponseHeaders(HttpServletResponse response) {
        Map<String, Collection<String>> headersMap = response.getHeaderNames().stream()
                .collect(Collectors.toMap(it -> it, response::getHeaders));
        return inlineHeaders(headersMap);
    }

    private String inlineHeaders(Map<String, Collection<String>> headersMap) {
        String inlineHeaders = headersMap.entrySet().stream()
                .map(entry ->
                {
                    String headerName = entry.getKey();
                    String headerValue = String.join(",", entry.getValue());
                    return headerName + "=" + headerValue;
                })
                .collect(Collectors.joining(","));
        return inlineHeaders;
    }

    private String formatQueryString(HttpServletRequest request) {
        return Optional.ofNullable(request.getQueryString())
                .map(qs -> "?" + qs)
                .orElse("");
    }
}
