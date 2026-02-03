package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.data.converter.StringCryptoConverter;
import com.csci4050.csci_cinemas.model.data.embeddable.Address;
import com.csci4050.csci_cinemas.model.data.embeddable.CardType;
import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.TemporalAdjusters;
import org.hibernate.validator.constraints.LuhnCheck;
import org.springframework.lang.Nullable;

/**
 * A debit or credit card
 */
@Entity
@Table(name = "payment_methods")
public class PaymentMethod extends BaseCsciCinemasEntity implements TemporalShiftable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_method_id")
    private long id;

    /**
     * The credit or debit card number associated with the payment method. Normalized by
     * {@link #normalizeCardNumber}
     */
    @Column(name = "card_number", nullable = false)
    @LuhnCheck
    @Convert(converter = StringCryptoConverter.class)
    private String number;

    /**
     * The {@link User} the payment method belongs to
     */
    @ManyToOne
    @JoinColumn(name = "cardholder_id", nullable = false)
    private User cardholder;

    /**
     * The type of payment card {@code this} is
     */
    @Column(name = "card_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private CardType type;

    /**
     * The month and year the payment method expires (first day of the month is always used)
     */
    @Column(nullable = false)
    private LocalDate expirationDate;

    /**
     * The address the payment method is associated with for billing
     */
    @Embedded
    private Address billingAddress;

    /**
     * Instantiates an uninitialized {@code PaymentMethod}.
     */
    public PaymentMethod() {}

    /**
     * Instantiates a {@code PaymentMethod}.
     *
     * @param cardholder the {@link User} the payment method belongs to
     * @param number the credit or debit card number associated with the payment method
     * @param type the type of payment card {@code this} is
     * @param expirationMonth the month that the credit card expires by
     * @param expirationYear the year that the credit card expires in
     * @param billingAddress the address the payment method is associated with for billing
     */
    public PaymentMethod(User cardholder, String number, CardType type,
        int expirationMonth, int expirationYear, Address billingAddress) {
        this.number = normalizeCardNumber(number);
        this.cardholder = cardholder;
        this.type = type;

        if (expirationYear < 100) {
            expirationYear += 2000;
        }

        this.expirationDate = LocalDate.of(expirationYear, expirationMonth, 1).with(
            TemporalAdjusters.lastDayOfMonth());
        this.billingAddress = billingAddress;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = normalizeCardNumber(number);
    }

    public User getCardholder() {
        return cardholder;
    }

    public void setCardholder(User cardholder) {
        this.cardholder = cardholder;
    }

    public CardType getType() {
        return type;
    }

    public void setType(CardType type) {
        this.type = type;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(int expirationMonth, int expirationYear) {
        this.expirationDate = LocalDate.of(expirationYear, expirationMonth, 1).with(
            TemporalAdjusters.lastDayOfMonth());
    }

    /**
     * Sets {@code this} {@code PaymentMethod}'s expiration month, using the existing expiration
     * year.
     *
     * @param expirationMonth the new expiration month to use
     */
    public void setExpirationMonth(int expirationMonth) {
        int year = (expirationDate != null) ? expirationDate.getYear() : LocalDate.now().getYear();
        this.setExpirationDate(expirationMonth, year);
    }

    /**
     * Gets the month number that {@code this} {@code PaymentMethod} expires in.
     * @return the month number that {@code this} {@code PaymentMethod} expires in
     */
    public int getExpirationMonth() {
        return expirationDate.getMonthValue();
    }

    /**
     * Sets {@code this} {@code PaymentMethod}'s expiration year, using the existing expiration
     * month.
     *
     * @param expirationYear the new expiration year to use
     */
    public void setExpirationYear(int expirationYear) {
        int month = (expirationDate != null) ? expirationDate.getMonthValue() : 1;
        if (expirationYear < 100) {
            expirationYear += 2000;
        }
        this.setExpirationDate(month, expirationYear);
    }

    /**
     * Gets the year number that {@code this} {@code PaymentMethod} expires in.
     * @return the year number that {@code this} {@code PaymentMethod} expires in
     */
    public int getExpirationYear() {
        return expirationDate.getYear();
    }

    public Address getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(Address billingAddress) {
        this.billingAddress = billingAddress;
    }

    /**
     * Gets the last four digits of {@code this} {@code PaymentMethod}'s card number.
     * @return the last four digits of {@code this} {@code PaymentMethod}'s card number
     */
    public String getLastFourDigits() {
        return number.substring(number.length() - 4);
    }

    public String getFormattedExpirationDate() {
        return getExpirationMonth() + "/" + String.valueOf(getExpirationYear()).substring(2);
    }

    /**
     * Determines whether {@code this} {@code PaymentMethod} is expired, given the current date.
     *
     * @return {@code true} if the current date is beyond the last day of the expiration month and
     * in or beyond the same year
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    /**
     * Updates the provided information for {@code this} {@code PaymentMethod}.
     *
     * @param number if provided, the new card number to use
     * @param type if provided, the new card type to use
     * @param expirationMonth if provided, the new expiration month to use
     * @param expirationYear if provided, the new expiration year to use
     * @param billingAddress if provided, the new billing address to use
     */
    public void update(
        @Nullable String number,
        @Nullable CardType type,
        @Nullable Integer expirationMonth,
        @Nullable Integer expirationYear,
        @Nullable Address billingAddress
    ) {
        if (number != null && !number.isEmpty()) {
            this.setNumber(number);
        }

        if (type != null) {
            this.setType(type);
        }

        if (expirationMonth != null) {
            this.setExpirationMonth(expirationMonth);
        }

        if (expirationYear != null) {
            this.setExpirationYear(expirationYear);
        }

        if (billingAddress != null) {
            this.setBillingAddress(billingAddress);
        }
    }

    /**
     * Normalizes the provided card number by removing all non-numeric characters.
     *
     * @param cardNumber the card number to normalize
     * @return the provided {@code cardNumber} with its non-numeric characters removed
     */
    public static String normalizeCardNumber(String cardNumber) {
        return cardNumber.replaceAll("[^0-9]", "");
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        Period period = Period.between(fromReference.toLocalDate(), toReference.toLocalDate());
        this.expirationDate = this.expirationDate.plus(period);
    }
}
