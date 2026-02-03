package com.csci4050.csci_cinemas.model.data.embeddable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Absolute ticket price construct for each age group
 */
@Embeddable
public class TicketPrice {

    /**
     * The price of the ticket for a child
     */
    @Column(name = "price_child")
    private float child;

    /**
     * The price of the ticket for an adult
     */
    @Column(name = "price_adult")
    private float adult;

    /**
     * The price of the ticket for a senior
     */
    @Column(name = "price_senior")
    private float senior;

    /**
     * Instantiates an uninitialized {@code TicketPrice}.
     */
    public TicketPrice() {}

    /**
     * Instantiates a {@code TicketPrice}.
     *
     * @param child the price of the ticket for a child
     * @param adult the price of the ticket for an adult
     * @param senior the price of the ticket for a senior
     */
    public TicketPrice(float child, float adult, float senior) {
        this.child = child;
        this.adult = adult;
        this.senior = senior;
    }

    public float getChild() {
        return child;
    }

    /**
     * Gets the child price represented as a currency string of format {@code $--.--}.
     * @return the child price represented as a currency string of format {@code $--.--}
     */
    public String getChildStr() {
        return String.format("$%.2f", child);
    }

    public void setChild(float child) {
        this.child = child;
    }

    public float getAdult() {
        return adult;
    }

    /**
     * Gets the adult price represented as a currency string of format {@code $--.--}.
     * @return the adult price represented as a currency string of format {@code $--.--}
     */
    public String getAdultStr() {
        return String.format("$%.2f", adult);
    }

    public void setAdult(float adult) {
        this.adult = adult;
    }

    public float getSenior() {
        return senior;
    }

    /**
     * Gets the senior price represented as a currency string of format {@code $--.--}.
     * @return the senior price represented as a currency string of format {@code $--.--}
     */
    public String getSeniorStr() {
        return String.format("$%.2f", senior);
    }

    public void setSenior(float senior) {
        this.senior = senior;
    }

    /**
     * Applies the provided discount to the ticket price, creating a new ticket price. This method
     * does NOT mutate the invoking {@code TicketPrice} instance.
     *
     * @param discount the {@link Discount} to apply to {@code this} {@code TicketPrice}
     * @return a new {@code TicketPrice} object with the provided {@code Discount} applied
     */
    public TicketPrice applyDiscount(Discount discount) {
        TicketPrice newTicketPrice = new TicketPrice(this.child, this.adult, this.senior);

        switch(discount.getDiscountType()) {
            case DiscountType.PERCENTAGE:
                newTicketPrice.child *= discount.getChildAmount();
                newTicketPrice.adult *= discount.getAdultAmount();
                newTicketPrice.senior *= discount.getSeniorAmount();
                break;
            case DiscountType.REPLACEMENT:
                newTicketPrice.child = discount.getChildAmount();
                newTicketPrice.adult = discount.getAdultAmount();
                newTicketPrice.senior = discount.getSeniorAmount();
                break;
            case DiscountType.SUBTRACTION:
                newTicketPrice.child = Math.max(0, this.child - discount.getChildAmount());
                newTicketPrice.adult = Math.max(0, this.adult - discount.getAdultAmount());
                newTicketPrice.senior = Math.max(0, this.senior - discount.getSeniorAmount());
                break;
        }
        return newTicketPrice;
    }
}
