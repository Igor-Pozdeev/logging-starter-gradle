package ru.pozdeev.loggingstarter.mask;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ru.pozdeev.loggingstarter.mask.strategy.DefaultMaskingStrategy;
import ru.pozdeev.loggingstarter.maskconfig.MaskConfigProperties;

import java.io.IOException;

public class MaskingService {

    private final ObjectMapper objectMapper;
    private final MaskConfigProperties properties;
    private final DefaultMaskingStrategy defaultStrategy;

    public MaskingService(ObjectMapper objectMapper, MaskConfigProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.defaultStrategy = new DefaultMaskingStrategy(properties.getMaskValue());
    }

    public String maskBody(Object json) throws IOException {
        var valueAsString = objectMapper.writeValueAsString(json);
        JsonNode root = objectMapper.readTree(valueAsString);
        maskSensitiveFields(root);
        return objectMapper.writeValueAsString(root);
    }

    private void maskSensitiveFields(JsonNode node) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            objectNode.fields().forEachRemaining(entry -> {
                String fieldName = entry.getKey();
                JsonNode value = entry.getValue();

                if (shouldMask(fieldName)) {
                    objectNode.set(fieldName, defaultStrategy.mask(value, fieldName));
                } else if (value.isObject() || value.isArray()) {
                    maskSensitiveFields(value);
                }
            });
        } else if (node.isArray()) {
            ArrayNode arrayNode = (ArrayNode) node;
            arrayNode.forEach(this::maskSensitiveFields);
        }
    }

    private boolean shouldMask(String fieldName) {
        return properties.getSensitiveFields().stream()
                .anyMatch(sensitive -> sensitive.equalsIgnoreCase(fieldName));
    }
}
