package ru.pozdeev.loggingstarter.webfilter;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;
import ru.pozdeev.loggingstarter.mask.MaskingService;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Optional;

@ControllerAdvice
public class WebLoggingRequestBodyAdvice extends RequestBodyAdviceAdapter {

    private static final Logger log = LoggerFactory.getLogger(WebLoggingRequestBodyAdvice.class);

    @Autowired
    private MaskingService maskingService;

    @Autowired
    private HttpServletRequest servletRequest;

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }
    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                Class<? extends HttpMessageConverter<?>> converterType) {
        var method = servletRequest.getMethod();
        var requestURI = servletRequest.getRequestURI() + formatQuerryString(servletRequest);


        String maskedBody;
        try {
            maskedBody = maskingService.maskBody(body);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        log.info("Тело запроса: {} {} {}", method, requestURI, maskedBody);

        return super.afterBodyRead(body, inputMessage, parameter, targetType, converterType);
    }

    private String formatQuerryString(HttpServletRequest request) {
        return Optional.ofNullable(request.getQueryString())
                .map(qs -> "?" + qs)
                .orElse(Strings.EMPTY);
    }
}
