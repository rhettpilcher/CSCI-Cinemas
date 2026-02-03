package com.csci4050.csci_cinemas.model.data.embeddable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * A discount on ticket prices
 */
@Embeddable
public class Discount {

    /**
     * The type of discount, dictating how it's applied
     * @see DiscountType
     */
    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    /**
     * The discount amount for child tickets
     */
    @Column
    private float childAmount;

    /**
     * The discount amount for adult tickets
     */
    @Column
    private float adultAmount;

    /**
     * The discount amount for senior tickets
     */
    @Column
    private float seniorAmount;

    /**
     * Instantiates an uninitialized {@code Discount}.
     */
    public Discount() {}

    /**
     * Instantiates a {@code Discount}.
     *
     * @param childAmount the amount to discount child tickets
     * @param adultAmount the amount to discount adult tickets
     * @param seniorAmount the amount to discount senior tickets
     */
    public Discount(DiscountType type, float childAmount, float adultAmount, float seniorAmount) {
        this.discountType = type;
        this.childAmount = childAmount;
        this.adultAmount = adultAmount;
        this.seniorAmount = seniorAmount;
    }

    public DiscountType getDiscountType() {
        return discountType;
    }

    public void setDiscountType(DiscountType discountType) {
        this.discountType = discountType;
    }

    public float getChildAmount() {
        return childAmount;
    }

    public void setChildAmount(float childAmount) {
        this.childAmount = childAmount;
    }

    public float getAdultAmount() {
        return adultAmount;
    }

    public void setAdultAmount(float adultAmount) {
        this.adultAmount = adultAmount;
    }

    public float getSeniorAmount() {
        return seniorAmount;
    }

    public void setSeniorAmount(float seniorAmount) {
        this.seniorAmount = seniorAmount;
    }
}
