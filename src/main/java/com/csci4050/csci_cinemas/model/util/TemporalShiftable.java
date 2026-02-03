package com.csci4050.csci_cinemas.model.util;

import java.time.LocalDateTime;

/**
 * A type capable of having its temporal attributes shifted by an arbitrary duration
 */
public interface TemporalShiftable {
    /**
     * Shifts all temporal attributes by the duration between {@code fromReference} and
     * {@code toReference}, inclusive.
     *
     * @param fromReference the original reference point that {@code this} instance's temporal
     *                      attributes are centered around
     * @param toReference the new reference point to center {@code this} instance's temporal
     *                    attributes around
     */
    void shift(LocalDateTime fromReference, LocalDateTime toReference);
}
