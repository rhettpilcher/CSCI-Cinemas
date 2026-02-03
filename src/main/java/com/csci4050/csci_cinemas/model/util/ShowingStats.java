package com.csci4050.csci_cinemas.model.util;

/**
 * A bundle of stats pertaining to a single movie showing
 */
public class ShowingStats {
    private float totalRevenue = 0f;
    private float fillPercent = 0f;
    private int seatsLeft = 0;
    private int bookingsMade = 0;

    /**
     * Creates a bundle of stats pertaining to a single movie showing.
     * @param totalRevenue the total revenue a showing has brought in
     * @param fillPercent the percentage of the showing's auditorium that has been filled
     * @param seatsLeft the number of seats left in the showing's auditorium
     * @param bookingsMade the number of bookings made for the showing
     */
    public ShowingStats(float totalRevenue, float fillPercent, int seatsLeft, int bookingsMade) {
        this.totalRevenue = totalRevenue;
        this.fillPercent = fillPercent;
        this.seatsLeft = seatsLeft;
        this.bookingsMade = bookingsMade;
    }

    public float getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(float totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public float getFillPercent() {
        return fillPercent;
    }

    public void setFillPercent(float fillPercent) {
        this.fillPercent = fillPercent;
    }

    public int getSeatsLeft() {
        return seatsLeft;
    }

    public void setSeatsLeft(int seatsLeft) {
        this.seatsLeft = seatsLeft;
    }

    public int getBookingsMade() {
        return bookingsMade;
    }

    public void setBookingsMade(int bookingsMade) {
        this.bookingsMade = bookingsMade;
    }
}
