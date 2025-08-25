package ru.pozdeev.loggingstarter.mask.strategy;

import com.fasterxml.jackson.databind.JsonNode;

public interface MaskingStrategy {
    JsonNode mask(JsonNode node, String fieldName);
}
