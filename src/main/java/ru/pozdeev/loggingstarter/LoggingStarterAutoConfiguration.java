package ru.pozdeev.loggingstarter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import ru.pozdeev.loggingstarter.aspect.LogExecutionAspect;
import ru.pozdeev.loggingstarter.mask.MaskingService;
import ru.pozdeev.loggingstarter.maskconfig.MaskConfigProperties;
import ru.pozdeev.loggingstarter.webfilter.WebLoggingFilter;
import ru.pozdeev.loggingstarter.webfilter.WebLoggingRequestBodyAdvice;

@AutoConfiguration
@EnableConfigurationProperties(MaskConfigProperties.class)
@ConditionalOnProperty(prefix = "logging", value = "enabled", havingValue = "true", matchIfMissing = true)
public class LoggingStarterAutoConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "logging", value = "log-exec-time", havingValue = "true")
    public LogExecutionAspect logExecutionAspect() {
        return new LogExecutionAspect();
    }

    @Bean
    @ConditionalOnProperty(prefix = "logging.web-logging", value = "enabled", havingValue = "true", matchIfMissing = true)
    public WebLoggingFilter webLoggingFilter() {
        return new WebLoggingFilter();
    }

    @Bean
    @ConditionalOnProperty(prefix = "logging.web-logging", value = {"enabled", "log-body"}, havingValue = "true")
    public WebLoggingRequestBodyAdvice webLoggingRequestBodyAdvice() {
        return new WebLoggingRequestBodyAdvice();
    }

    @Bean
    public MaskingService maskingService(ObjectMapper objectMapper, MaskConfigProperties properties) {
        return new MaskingService(objectMapper, properties);
    }
}
