package com.csci4050.csci_cinemas.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * User-related app configurations
 */
@Configuration
@ConfigurationProperties(prefix = "app.user")
public class UserConfig {
    private int maxPaymentMethods;
    private int minPwResetCooldownMins;
    private int maxPwResetLinkValidMins;
    private int minVerificationCooldownMins;
    private int maxVerificationCodeValidMins;
    private boolean enrolledInPromosByDefault;

    public int getMaxPaymentMethods() {
        return maxPaymentMethods;
    }

    public void setMaxPaymentMethods(int maxPaymentMethods) {
        this.maxPaymentMethods = maxPaymentMethods;
    }

    public int getMinPwResetCooldownMins() {
        return minPwResetCooldownMins;
    }

    public void setMinPwResetCooldownMins(int minPwResetCooldownMins) {
        this.minPwResetCooldownMins = minPwResetCooldownMins;
    }

    public boolean isEnrolledInPromosByDefault() {
        return enrolledInPromosByDefault;
    }

    public void setEnrolledInPromosByDefault(boolean enrolledInPromosByDefault) {
        this.enrolledInPromosByDefault = enrolledInPromosByDefault;
    }

    public int getMaxPwResetLinkValidMins() {
        return maxPwResetLinkValidMins;
    }

    public void setMaxPwResetLinkValidMins(int maxPwResetLinkValidMins) {
        this.maxPwResetLinkValidMins = maxPwResetLinkValidMins;
    }

    public int getMinVerificationCooldownMins() {
        return minVerificationCooldownMins;
    }

    public void setMinVerificationCooldownMins(int minVerificationCooldownMins) {
        this.minVerificationCooldownMins = minVerificationCooldownMins;
    }

    public int getMaxVerificationCodeValidMins() {
        return maxVerificationCodeValidMins;
    }

    public void setMaxVerificationCodeValidMins(int maxVerificationCodeValidMins) {
        this.maxVerificationCodeValidMins = maxVerificationCodeValidMins;
    }
}
