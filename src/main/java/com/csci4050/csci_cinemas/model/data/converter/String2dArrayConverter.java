package com.csci4050.csci_cinemas.model.data.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.io.IOException;

/**
 * Handles POJO to 2D String Array JSON conversion and back.
 */
@Converter
public class String2dArrayConverter implements AttributeConverter<String[][], String> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(String[][] pojoData) {
        try {
            return mapper.writeValueAsString(pojoData);
        } catch (JsonProcessingException e) {
            return "{[[]]}";
        }
    }

    @Override
    public String[][] convertToEntityAttribute(String dbData) {
        try {
            return mapper.readValue(dbData, String[][].class);
        } catch (IOException e) {
            return new String[0][];
        }
    }
}
