package com.csci4050.csci_cinemas.model.util;

import com.csci4050.csci_cinemas.model.data.embeddable.Discount;
import com.csci4050.csci_cinemas.model.data.embeddable.TicketPrice;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * A bundle of order details, providing a complete picture of a {@link Booking}.
 */
public class OrderDetails {
    // Booking that these details wrap
    private Booking booking;

    // Itemized breakdown
    private int numChildTickets = 0;
    private int numAdultTickets = 0;
    private int numSeniorTickets = 0;

    // Subtotals and non-itemized costs/deductions
    private float taxPercent = 0;
    private float serviceFeePercent = 0;

    // Booking details
    private List<String> seats;
    private String movieTitle;
    private Instant showingStart;

    public OrderDetails() {}

    /**
     * Instantiates an {@code OrderDetails} object with the fields provided by the
     * {@link OrderDetailsBuilder}.
     *
     * @param builder the {@code OrderDetailsBuilder} to pull fields from
     */
    public OrderDetails(OrderDetailsBuilder builder) {
        this.booking = builder.bBooking;

        this.numChildTickets = builder.bcNum;
        this.numAdultTickets = builder.baNum;
        this.numSeniorTickets = builder.bsNum;

        this.taxPercent = builder.bTaxPercent;
        this.serviceFeePercent = builder.bServiceFeePercent;

        this.seats = builder.bSeats;
        this.movieTitle = builder.bTitle;
        this.showingStart = builder.bStart;
    }

    public OrderDetails(Booking booking, int numChildTickets, int numAdultTickets,
        int numSeniorTickets, float taxPercent, float serviceFeePercent, List<String> seats,
        String movieTitle, Instant showingStart
    ) {
        this.booking = booking;

        this.numChildTickets = numChildTickets;
        this.numAdultTickets = numAdultTickets;
        this.numSeniorTickets = numSeniorTickets;

        this.taxPercent = taxPercent;
        this.serviceFeePercent = serviceFeePercent;

        this.seats = seats;
        this.movieTitle = movieTitle;
        this.showingStart = showingStart;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public int getNumChildTickets() {
        return numChildTickets;
    }

    public void setNumChildTickets(int numChildTickets) {
        this.numChildTickets = numChildTickets;
    }

    public int getNumAdultTickets() {
        return numAdultTickets;
    }

    public void setNumAdultTickets(int numAdultTickets) {
        this.numAdultTickets = numAdultTickets;
    }

    public int getNumSeniorTickets() {
        return numSeniorTickets;
    }

    public void setNumSeniorTickets(int numSeniorTickets) {
        this.numSeniorTickets = numSeniorTickets;
    }

    /**
     * Gets the total number of tickets purchased as part of the booking.
     * @return the total number of tickets purchased as part of the booking
     */
    public int getTotalNumTickets() {
        return getNumChildTickets() + getNumAdultTickets() + getNumSeniorTickets();
    }

    public float getTaxPercent() {
        return taxPercent;
    }

    public void setTaxPercent(float taxPercent) {
        this.taxPercent = taxPercent;
    }

    /**
     * Gets the percent paid in tax, represented as a string of format {@code --.--%}.
     * @return the percent paid in tax, represented as a string of format {@code --.--%}
     */
    public String getTaxPercentStr() {
        return String.format("%.2f", taxPercent * 100) + "%";
    }

    /**
     * Gets the amount paid in taxes
     * @return the amount paid in taxes
     */
    public float getTaxAmount() {
        return getSubTotal() * taxPercent;
    }

    /**
     * Gets the total amount paid in tax, represented as a currency string of format {@code $--.--}.
     * @return the total amount paid in tax, represented as a currency string of format
     * {@code $--.--}
     */
    public String getTaxAmountStr() {
        return String.format("$%.2f", getTaxAmount());
    }

    public float getServiceFeePercent() {
        return serviceFeePercent;
    }

    /**
     * Gets the percent paid as part of the service fee, represented as a string of format
     * {@code --.--%}.
     * @return the percent paid as part of the service fee, represented as a string of format
     * {@code --.--%}
     */
    public String getServiceFeePercentStr() {
        return String.format("%.2f", serviceFeePercent * 100) + "%";
    }

    public void setServiceFeePercent(float serviceFeePercent) {
        this.serviceFeePercent = serviceFeePercent;
    }

    /**
     * Gets the amount paid in service fees
     * @return the amount paid in service fees
     */
    public float getServiceFeeAmount() {
        return getSubTotal() * serviceFeePercent;
    }

    /**
     * Gets the total amount paid in service fees, represented as a currency string of format
     * {@code $--.--}.
     * @return the total amount paid in service fees, represented as a currency string of format
     * {@code $--.--}
     */
    public String getServiceFeeAmountStr() {
        return String.format("$%.2f", getServiceFeeAmount());
    }

    /**
     * Gets the total amount paid in taxes and service fees.
     * @return the total amount paid in taxes and service fees
     */
    public float getTaxesFeesAmount() {
        return getTaxAmount() + getServiceFeeAmount();
    }

    /**
     * Gets the total amount paid in taxes and service fees, represented as a currency string of
     * format {@code $--.--}.
     * @return the total amount paid in taxes and service fees, represented as a currency string of
     * format {@code $--.--}
     */
    public String getTaxesFeesAmountStr() {
        return String.format("$%.2f", getTaxesFeesAmount());
    }

    /**
     * Gets the total amount paid for child tickets, absent of any deductions from promotions.
     * @return the total amount paid for child tickets, absent of any deductions from promotions
     */
    public float getChildTotal() {
        return numChildTickets * booking.getShowing().getPrices().getChild();
    }

    /**
     * Gets the total amount paid for child tickets, represented as a currency string of format
     * {@code $--.--}.
     *
     * @return the total amount paid for child tickets, represented as a currency string of format
     * {@code $--.--}
     * @see #getChildTotal()
     */
    public String getChildTotalStr() {
        return String.format("$%.2f", getChildTotal());
    }

    /**
     * Gets the total amount paid for adult tickets, absent of any deductions from promotions.
     * @return the total amount paid for adult tickets, absent of any deductions from promotions
     */
    public float getAdultTotal() {
        return numAdultTickets * booking.getShowing().getPrices().getAdult();
    }

    /**
     * Gets the total amount paid for adult tickets, represented as a currency string of format
     * {@code $--.--}.
     *
     * @return the total amount paid for adult tickets, represented as a currency string of format
     * {@code $--.--}
     * @see #getAdultTotal()
     */
    public String getAdultTotalStr() {
        return String.format("$%.2f", getAdultTotal());
    }

    /**
     * Gets the total amount paid for senior tickets, absent of any deductions from promotions.
     * @return the total amount paid for senior tickets, absent of any deductions from promotions
     */
    public float getSeniorTotal() {
        return numSeniorTickets * booking.getShowing().getPrices().getSenior();
    }

    /**
     * Gets the total amount paid for senior tickets, represented as a currency string of format
     * {@code $--.--}.
     *
     * @return the total amount paid for senior tickets, represented as a currency string of format
     * {@code $--.--}
     * @see #getSeniorTotal()
     */
    public String getSeniorTotalStr() {
        return String.format("$%.2f", getSeniorTotal());
    }

    /**
     * Gets the total amount paid before taxes and any discounts have been applied.
     * @return the total amount paid before taxes and any discounts have been applied
     */
    public float getSubTotalPreDiscount() {
        return getChildTotal() + getAdultTotal() + getSeniorTotal();
    }

    /**
     * Gets the total amount paid before taxes and any discounts have been applied, represented as a
     * currency string of format {@code $--.--}.
     *
     * @return the total amount paid before taxes and any discounts have been applied, represented
     * as a currency string of format {@code $--.--}
     * @see #getSubTotalPreDiscount()
     */
    public String getSubTotalPreDiscountStr() {
        return String.format("$%.2f", getSubTotalPreDiscount());
    }

    /**
     * Gets the timestamp of the booking's completion in EDT.
     * @return the timestamp of the booking's completion in EDT
     */
    public LocalDateTime getTimestampAsLocalDateTime() {
        return LocalDateTime.ofInstant(booking.getCompleted(), ZoneId.of("America/New_York"));
    }

    /**
     * The timestamp of the booking's completion in EDT represented as a string.
     * @return the timestamp of the booking's completion in EDT represented as a string of format
     * {@code <MonthName> <dayOfMonth>, <4digitYear> at <hour>:<minutes><am/pm>}
     */
    public String getTimestampStr() {
        DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("LLLL d, yyyy 'at' hh:mma");
        return getTimestampAsLocalDateTime().format(dtFormatter);
    }

    /**
     * Gets the amount saved by the applied promo, if a promo was applied to the booking.
     * @return the amount saved by the applied promo, if a promo was applied to the booking
     */
    public float getPromoDeduction() {
        float amountSaved = 0;
        if (booking.wasPromotionUsed()) {
            TicketPrice basePrices = booking.getShowing().getPrices();
            Discount discount = booking.getPromotionUsed().getDiscount();
            TicketPrice discountedPrices = basePrices.applyDiscount(discount);

            float discountedChildCost = numChildTickets * discountedPrices.getChild();
            float discountedAdultCost = numAdultTickets * discountedPrices.getAdult();
            float discountedSeniorCost = numSeniorTickets * discountedPrices.getSenior();

            float discountedCost = discountedChildCost + discountedAdultCost + discountedSeniorCost;
            amountSaved = getSubTotalPreDiscount() - discountedCost;
        }
        return amountSaved;
    }

    /**
     * Gets the amount saved by the applied promo, if a promo was applied to the booking, as a
     * currency string of format {@code $--.--}.
     * @return the amount saved by the applied promo, if a promo was applied to the booking, as a
     * currency string of format {@code $--.--}
     */
    public String getPromoDeductionStr() {
        return String.format("-$%.2f", getPromoDeduction());
    }

    /**
     * Gets the total amount paid before taxes, after discounts have been applied.
     * @return the total amount paid before taxes, after discounts have been applied
     */
    public float getSubTotal() {
        return getSubTotalPreDiscount() - getPromoDeduction();
    }

    /**
     * Gets the total amount paid before taxes, after discounts have been applied, represented as a
     * currency string of format {@code $--.--}.
     *
     * @return the total amount paid before taxes, after discounts have been applied, represented
     * as a currency string of format {@code $--.--}
     * @see #getSubTotal()
     */
    public String getSubTotalStr() {
        return String.format("$%.2f", getSubTotal());
    }

    /**
     * Gets the total amount paid after taxes and discounts have been applied.
     * @return the total amount paid after taxes and discounts have been applied
     */
    public float getTotal() {
        return getSubTotal() + getTaxAmount() + getServiceFeeAmount();
    }

    /**
     * Gets the total amount paid after taxes and discounts have been applied, represented as a
     * currency string of format {@code $--.--}.
     *
     * @return the total amount paid after taxes and discounts have been applied, represented as a
     * currency string of format {@code $--.--}
     * @see #getTotal()
     */
    public String getTotalStr() {
        return String.format("$%.2f", getTotal());
    }

    public void setSeats(List<String> seats) {
        this.seats = seats;
    }

    public List<String> getSeats() {
        return seats;
    }

    /**
     * Gets the seat labels included in this booking as a comma-separated string list.
     * @return the seat labels included in this booking as a comma-separated string list
     */
    public String getSeatsStr() {
        return String.join(", ", seats);
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public Instant getShowingStart() {
        return showingStart;
    }

    public void setShowingStart(Instant showingStart) {
        this.showingStart = showingStart;
    }

    /**
     * Gets the start time of the booking's showing formatted as {@code MM/dd/yy at hh:mma}.
     * @return the start time of the booking's showing formatted as {@code MM/dd/yy at hh:mma}
     */
    public String getShowingStartStr() {
        DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("hh:mma 'on' LLLL d, yyyy");
        LocalDateTime ldt = LocalDateTime.ofInstant(
            showingStart, ZoneId.of("America/New_York"));
        return ldt.format(dtFormatter);
    }

    /**
     * Builder for {@link OrderDetails}
     */
    public static class OrderDetailsBuilder {
        // Booking that these details wrap
        private Booking bBooking;

        // Itemized breakdown
        private int bcNum = 0;
        private int baNum = 0;
        private int bsNum = 0;

        // Subtotals and non-itemized costs/deductions
        private float bTaxPercent = 0;
        private float bServiceFeePercent = 0;

        // Booking details
        private List<String> bSeats;
        private String bTitle;
        private Instant bStart;

        public OrderDetailsBuilder(Booking booking) {
            this.bBooking = booking;
        }

        /**
         * Sets the showing/movie details of the booking.
         * @param movieTitle the title of the movie the booking is for
         * @param showingStart the start time of the showing
         * @return the modified {@code OrderDetailsBuilder}
         */
        public OrderDetailsBuilder setShowDetails(String movieTitle, Instant showingStart) {
            this.bTitle = movieTitle;
            this.bStart = showingStart;
            return this;
        }

        /**
         * Sets the labels of the seats reserved as part of the booking.
         * @param seats a list of the seat labels reserved as part of the booking
         * @return the modified {@code OrderDetailsBuilder}
         */
        public OrderDetailsBuilder setSeats(List<String> seats) {
            this.bSeats = seats;
            return this;
        }

        /**
         * Sets the number of child, adult, and senior tickets bought as part of the booking.
         *
         * @param child the number of child tickets included in the booking
         * @param adult the number of adult tickets included in the booking
         * @param senior the number of senior tickets included in the booking
         * @return the modified {@code OrderDetailsBuilder}
         */
        public OrderDetailsBuilder setTicketCounts(int child, int adult, int senior) {
            this.bcNum = child;
            this.baNum = adult;
            this.bsNum = senior;
            return this;
        }

        /**
         * Sets the tax percentage applied to the purchase.
         *
         * @param amount the percent tax applied to the purchase as a decimal (e.g. 7% -> 0.07)
         */
        public OrderDetailsBuilder setTaxPercent(float amount) {
            this.bTaxPercent = amount;
            return this;
        }

        /**
         * Sets the service fee percentage applied to the purchase.
         *
         * @param amount the service fee percentage applied to the purchase as a decimal
         *               (e.g. 7% -> 0.07)
         */
        public OrderDetailsBuilder setServiceFeePercent(float amount) {
            this.bServiceFeePercent = amount;
            return this;
        }

        /**
         * Instantiates an {@link OrderDetails} object with the properties provided to {@code this}
         * {@code OrderDetailsBuilder}.
         *
         * @return an {@link OrderDetails} instance with fields initialized to what's been specified
         * in {@code this} {@code OrderDetailsBuilder}
         */
        public OrderDetails build() {
            return new OrderDetails(this);
        }
    }
}
