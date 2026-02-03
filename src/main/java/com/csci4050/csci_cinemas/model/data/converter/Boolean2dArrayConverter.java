package com.csci4050.csci_cinemas.model.data.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.io.IOException;

/**
 * Handles POJO to 2D Boolean Array JSON conversion and back.
 */
@Converter
public class Boolean2dArrayConverter implements AttributeConverter<boolean[][], String> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(boolean[][] pojoData) {
        try {
            return mapper.writeValueAsString(pojoData);
        } catch (JsonProcessingException e) {
            return "{[[]]}";
        }
    }

    @Override
    public boolean[][] convertToEntityAttribute(String dbData) {
        try {
            return mapper.readValue(dbData, boolean[][].class);
        } catch (IOException e) {
            return new boolean[0][];
        }
    }
}

