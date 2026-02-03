package com.csci4050.csci_cinemas.model.data.embeddable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Types of ticket discounts
 */
public enum DiscountType {
    /**
     * Percentage-based discounts, such as "5% off"
     */
    PERCENTAGE,

    /**
     * Subtraction-based discounts, such as "$5 off"
     */
    SUBTRACTION,

    /**
     * Replacement-based discounts, such as "now $5"
     */
    REPLACEMENT;

    private static Map<String, DiscountType> namesMap = new HashMap<>();

    static {
        namesMap.put("Percentage", PERCENTAGE);
        namesMap.put("Subtraction", SUBTRACTION);
        namesMap.put("Replacement", REPLACEMENT);
    }

    @JsonCreator
    public static DiscountType forValue(String value) {
        return namesMap.get(value);
    }

    @JsonValue
    public String toValue() {
        for (Entry<String, DiscountType> entry : namesMap.entrySet()) {
            if (entry.getValue() == this)
                return entry.getKey();
        }

        return null; // or fail
    }

    public static List<String> getNames() {
        return namesMap.keySet().stream().toList();
    }
}
