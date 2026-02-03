package com.csci4050.csci_cinemas.model.util;

/**
 * A bundle of stats pertaining to a single promotion
 */
public class PromoStats {
    private float revenueGenerated = 0f;
    private float percentUsing = 0f;
    private int numUses = 0;

    public PromoStats(float revenueGenerated, float percentUsing, int numUses) {
        this.revenueGenerated = revenueGenerated;
        this.percentUsing = percentUsing;
        this.numUses = numUses;
    }

    public float getRevenueGenerated() {
        return revenueGenerated;
    }

    public void setRevenueGenerated(float revenueGenerated) {
        this.revenueGenerated = revenueGenerated;
    }

    public float getPercentUsing() {
        return percentUsing;
    }

    public void setPercentUsing(float percentUsing) {
        this.percentUsing = percentUsing;
    }

    public int getNumUses() {
        return numUses;
    }

    public void setNumUses(int numUses) {
        this.numUses = numUses;
    }
}
