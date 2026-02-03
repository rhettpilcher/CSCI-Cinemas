package com.csci4050.csci_cinemas.model.util;

/**
 * A bundle of stats for the entire cinema
 */
public class CinemaStats {
    private float totalRevenue = 0f;
    private int totalNumBookings = 0;
    private float revenueToDate = 0f;
    private int bookingsToDate = 0;
    private float avgLifetimeValue = 0f;
    private float avgNumLifetimeBookings = 0f;
    private float avgShowingFillPercent = 0f;
    private float avgRevenuePerShowing = 0f;
    private float avgNumTixPerBooking = 0f;
    private float avgRevenuePerBooking = 0f;

    /**
     * Instantiates a bundle of {@code CinemaStats}.
     *
     * @param totalRevenue the total revenue the cinema has brought in throughout its lifetime
     * @param totalNumBookings the total number of bookings made in the cinema's lifetime
     * @param revenueToDate the total revenue brought in to date THIS year
     * @param bookingsToDate the total number of bookings made to date THIS year
     * @param avgLifetimeValue the average lifetime value of a single customer
     * @param avgNumLifetimeBookings the average number of bookings made by a single customer
     * @param avgShowingFillPercent the average fill percentage of a single showing
     * @param avgRevenuePerShowing the average revenue per showing
     * @param avgNumTixPerBooking the average number of tickets purchased per booking
     * @param avgRevenuePerBooking the average revenue per booking
     */
    public CinemaStats(float totalRevenue, int totalNumBookings, float revenueToDate,
        int bookingsToDate, float avgLifetimeValue, float avgNumLifetimeBookings,
        float avgShowingFillPercent, float avgRevenuePerShowing, float avgNumTixPerBooking,
        float avgRevenuePerBooking
    ) {
        this.totalRevenue = totalRevenue;
        this.totalNumBookings = totalNumBookings;
        this.revenueToDate = revenueToDate;
        this.bookingsToDate = bookingsToDate;
        this.avgLifetimeValue = avgLifetimeValue;
        this.avgNumLifetimeBookings = avgNumLifetimeBookings;
        this.avgShowingFillPercent = avgShowingFillPercent;
        this.avgRevenuePerShowing = avgRevenuePerShowing;
        this.avgNumTixPerBooking = avgNumTixPerBooking;
        this.avgRevenuePerBooking = avgRevenuePerBooking;
    }

    public float getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(float totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getTotalNumBookings() {
        return totalNumBookings;
    }

    public void setTotalNumBookings(int totalNumBookings) {
        this.totalNumBookings = totalNumBookings;
    }

    public float getRevenueToDate() {
        return revenueToDate;
    }

    public void setRevenueToDate(float revenueToDate) {
        this.revenueToDate = revenueToDate;
    }

    public int getBookingsToDate() {
        return bookingsToDate;
    }

    public void setBookingsToDate(int bookingsToDate) {
        this.bookingsToDate = bookingsToDate;
    }

    public float getAvgLifetimeValue() {
        return avgLifetimeValue;
    }

    public void setAvgLifetimeValue(float avgLifetimeValue) {
        this.avgLifetimeValue = avgLifetimeValue;
    }

    public float getAvgNumLifetimeBookings() {
        return avgNumLifetimeBookings;
    }

    public void setAvgNumLifetimeBookings(float avgNumLifetimeBookings) {
        this.avgNumLifetimeBookings = avgNumLifetimeBookings;
    }

    public float getAvgShowingFillPercent() {
        return avgShowingFillPercent;
    }

    public void setAvgShowingFillPercent(float avgShowingFillPercent) {
        this.avgShowingFillPercent = avgShowingFillPercent;
    }

    public float getAvgRevenuePerShowing() {
        return avgRevenuePerShowing;
    }

    public void setAvgRevenuePerShowing(float avgRevenuePerShowing) {
        this.avgRevenuePerShowing = avgRevenuePerShowing;
    }

    public float getAvgNumTixPerBooking() {
        return avgNumTixPerBooking;
    }

    public void setAvgNumTixPerBooking(float avgNumTixPerBooking) {
        this.avgNumTixPerBooking = avgNumTixPerBooking;
    }

    public float getAvgRevenuePerBooking() {
        return avgRevenuePerBooking;
    }

    public void setAvgRevenuePerBooking(float avgRevenuePerBooking) {
        this.avgRevenuePerBooking = avgRevenuePerBooking;
    }
}
