package com.csci4050.csci_cinemas.model.data.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.springframework.core.env.Environment;

/**
 * Column encryptor
 */
@Converter
public class StringCryptoConverter  implements AttributeConverter<String, String> {
    private static final String ENCRYPTION_PW_PROPERTY = "jasypt.encryptor.password";
    private final StandardPBEStringEncryptor encryptor;

    public StringCryptoConverter(Environment env) {
        this.encryptor = new StandardPBEStringEncryptor();
        this.encryptor.setPassword(env.getProperty(ENCRYPTION_PW_PROPERTY));
    }

    @Override
    public String convertToDatabaseColumn(String s) {
        return encryptor.encrypt(s);
    }

    @Override
    public String convertToEntityAttribute(String s) {
        return encryptor.decrypt(s);
    }
}
