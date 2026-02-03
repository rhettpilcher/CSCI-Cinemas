package com.csci4050.csci_cinemas.model.util;

import com.csci4050.csci_cinemas.model.data.embeddable.SeatLocation;

/**
 * A single seat in an auditorium
 */
public class Seat {
    private String label;
    private SeatLocation location;
    private boolean vacant;

    public Seat(String label, SeatLocation location, boolean vacant) {
        this.label = label;
        this.location = location;
        this.vacant = vacant;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public SeatLocation getLocation() {
        return location;
    }

    public void setLocation(SeatLocation location) {
        this.location = location;
    }

    public boolean isVacant() {
        return vacant;
    }

    public void setVacant(boolean vacant) {
        this.vacant = vacant;
    }
}
