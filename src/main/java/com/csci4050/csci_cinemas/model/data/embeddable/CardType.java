package com.csci4050.csci_cinemas.model.data.embeddable;

/**
 * The type of payment card being used
 */
public enum CardType {
    CREDIT,
    DEBIT;

    public static CardType of(String value) {
        String normalizedValue = value.toUpperCase();
        if (normalizedValue.equals("CREDIT")) {
            return CREDIT;
        } else if (normalizedValue.equals("DEBIT")) {
            return DEBIT;
        } else {
            throw new IllegalArgumentException("Invalid card type");
        }
    }

    public String toString() {
        return switch (this.name()) {
            case "CREDIT" -> "Credit";
            case "DEBIT" -> "Debit";
            default -> "Unknown";
        };
    }
}
