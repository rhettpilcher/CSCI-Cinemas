package com.csci4050.csci_cinemas.model.util;

/**
 * A bundle of stats for a single movie
 */
public class MovieStats {
    private float totalRevenue = 0f;
    private float avgRevPerBooking = 0f;
    private float avgRevPerShowing = 0f;

    private float percentChildTix = 0f;
    private float percentAdultTix = 0f;
    private float percentSeniorTix = 0f;

    private int totalBookings = 0;

    private float avgFillPercent = 0f;

    /**
     * Instantiates a bundle of {@code MovieStats}.
     *
     * @param totalRevenue the total revenue a movie brought in
     * @param avgRevPerBooking the average revenue per booking
     * @param avgRevPerShowing the average revenue brought in per showing
     * @param percentChildTix the percentage of total tickets sold for children
     * @param percentAdultTix the percentage of total tickets sold for adults
     * @param percentSeniorTix the percentage of total tickets sold for seniors
     * @param totalBookings the total number of bookings made for the movie
     * @param avgFillPercent the average fill percentage for showings of the movie
     */
    public MovieStats(
        float totalRevenue,
        float avgRevPerBooking,
        float avgRevPerShowing,
        float percentChildTix,
        float percentAdultTix,
        float percentSeniorTix,
        int totalBookings,
        float avgFillPercent
    ) {
        this.totalRevenue = totalRevenue;
        this.avgRevPerBooking = avgRevPerBooking;
        this.avgRevPerShowing = avgRevPerShowing;

        this.percentChildTix = percentChildTix;
        this.percentAdultTix = percentAdultTix;
        this.percentSeniorTix = percentSeniorTix;

        this.totalBookings = totalBookings;

        this.avgFillPercent = avgFillPercent;
    }

    public float getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(float totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public float getAvgRevPerBooking() {
        return avgRevPerBooking;
    }

    public void setAvgRevPerBooking(float avgRevPerBooking) {
        this.avgRevPerBooking = avgRevPerBooking;
    }

    public float getAvgRevPerShowing() {
        return avgRevPerShowing;
    }

    public void setAvgRevPerShowing(float avgRevPerShowing) {
        this.avgRevPerShowing = avgRevPerShowing;
    }

    public float getPercentChildTix() {
        return percentChildTix;
    }

    public void setPercentChildTix(float percentChildTix) {
        this.percentChildTix = percentChildTix;
    }

    public float getPercentAdultTix() {
        return percentAdultTix;
    }

    public void setPercentAdultTix(float percentAdultTix) {
        this.percentAdultTix = percentAdultTix;
    }

    public float getPercentSeniorTix() {
        return percentSeniorTix;
    }

    public void setPercentSeniorTix(float percentSeniorTix) {
        this.percentSeniorTix = percentSeniorTix;
    }

    public int getTotalBookings() {
        return totalBookings;
    }

    public void setTotalBookings(int totalBookings) {
        this.totalBookings = totalBookings;
    }

    public float getAvgFillPercent() {
        return avgFillPercent;
    }

    public void setAvgFillPercent(float avgFillPercent) {
        this.avgFillPercent = avgFillPercent;
    }
}
