package com.csci4050.csci_cinemas.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Booking-related app configurations
 */
@Configuration
@ConfigurationProperties(prefix = "app.booking")
public class BookingConfig {
    private float taxPercent;
    private float onlineServiceFeePercent;


    public float getTaxPercent() {
        return taxPercent;
    }

    public void setTaxPercent(float taxPercent) {
        this.taxPercent = taxPercent;
    }

    public float getOnlineServiceFeePercent() {
        return onlineServiceFeePercent;
    }

    public void setOnlineServiceFeePercent(float onlineServiceFeePercent) {
        this.onlineServiceFeePercent = onlineServiceFeePercent;
    }
}
