package ru.pozdeev.loggingstarter.mask.strategy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;

public class DefaultMaskingStrategy implements MaskingStrategy {
    private final String maskValue;

    public DefaultMaskingStrategy(String maskValue) {
        this.maskValue = maskValue;
    }

    @Override
    public JsonNode mask(JsonNode node, String fieldName) {
        if (node.isValueNode()) {
            return new TextNode(maskValue);
        }
        return node;
    }
}
