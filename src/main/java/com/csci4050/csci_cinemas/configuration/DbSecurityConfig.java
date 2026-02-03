package com.csci4050.csci_cinemas.configuration;

import com.csci4050.csci_cinemas.model.data.converter.StringCryptoConverter;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Database security configuration beans
 */
@Configuration
public class DbSecurityConfig implements EnvironmentAware {
    private Environment env;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public StringCryptoConverter stringCryptoConverter() {
        return new StringCryptoConverter(env);
    }

    @Override
    public void setEnvironment(Environment environment) {
        this.env = environment;
    }
}
