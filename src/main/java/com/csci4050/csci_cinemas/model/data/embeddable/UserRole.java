package com.csci4050.csci_cinemas.model.data.embeddable;

import org.springframework.security.core.GrantedAuthority;

/**
 * The role of a user
 */
public enum UserRole implements GrantedAuthority {
    /**
     * Default user role
     */
    DEFAULT,

    /**
     * Admin role
     */
    ADMIN;

    @Override
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
