package com.csci4050.csci_cinemas.model.data.embeddable;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.model.data.converter.StringCryptoConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.Length;

/**
 * A physical mailing address
 */
@Embeddable
public class Address {

    /**
     * The first line of an address (street number, street name). Normalized by
     * {@link #removeSurroundingWhitespace}.
     */
    @Column(name = "address_line_1")
    @Length(max = 64)
    @Convert(converter = StringCryptoConverter.class)
    private String addressLine1;

    /**
     * The second line of an address (apartment number/auxiliary info). Normalized by
     * {@link #removeSurroundingWhitespace}.
     */
    @Column(name = "address_line_2")
    @Length(max = 32)
    @Convert(converter = StringCryptoConverter.class)
    private String addressLine2;

    /**
     * The name of the U.S. city. Normalized by {@link #removeSurroundingWhitespace}.
     */
    @Column
    @Length(max = 32)
    @Convert(converter = StringCryptoConverter.class)
    private String city;

    /**
     * The name of the U.S. state. Normalized by {@link #removeSurroundingWhitespace}.
     */
    @Column
    @Length(min = 4, max = 16)
    @Convert(converter = StringCryptoConverter.class)
    private String state;

    /**
     * The U.S. ZIP Code. Normalized by {@link #removeSurroundingWhitespace}.
     */
    @Column
    @Length(min = 5, max = 5)
    @Pattern(regexp = "^[0-9]{5}(?:-[0-9]{4})?$")
    @Convert(converter = StringCryptoConverter.class)
    private String zipCode;

    /**
     * Instantiates an uninitialized {@code Address}.
     */
    public Address() {}

    /**
     * Instantiates an {@code Address}.
     *
     * @param addressLine1 the first line of an address (street number, street name)
     * @param addressLine2 the second line of an address (apartment number/auxiliary info)
     * @param city the name of the U.S. city
     * @param state the name of the U.S. state
     * @param zipCode the U.S. ZIP Code
     */
    public Address(String addressLine1, String addressLine2, String city, String state,
        String zipCode) {
        this.setAddressLine1(addressLine1);
        this.setAddressLine2(addressLine2);
        this.setCity(city);
        this.setState(state);
        this.setZipCode(zipCode);
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        if (addressLine1 != null) {
            this.addressLine1 = removeSurroundingWhitespace(addressLine1);
        } else {
            this.addressLine1 = null;
        }
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        if (addressLine2 != null) {
            this.addressLine2 = removeSurroundingWhitespace(addressLine2);
        } else {
            this.addressLine2 = null;
        }
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        if (city != null) {
            this.city = removeSurroundingWhitespace(city);
        } else {
            this.city = null;
        }
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        if (state != null) {
            this.state = removeSurroundingWhitespace(state);
        } else {
            this.state = null;
        }
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        if (zipCode != null) {
            this.zipCode = removeSurroundingWhitespace(zipCode);
        } else {
            this.zipCode = null;
        }
    }

    /**
     * Updates the {@code this} {@code Address} to any of the provided {@code updatedData}'s
     * non-null values.
     *
     * @param updatedData the updated data to use when updating {@code this} {@code Address}
     */
    public void update(Address updatedData) {
        if (ArgAssessor.shouldUpdate(this.addressLine1, updatedData.addressLine1)) {
            this.setAddressLine1(updatedData.addressLine1);
        }

        // Since this value is optional
        this.setAddressLine2(updatedData.addressLine2);

        if (ArgAssessor.shouldUpdate(this.city, updatedData.city)) {
            this.setCity(updatedData.city);
        }

        if (ArgAssessor.shouldUpdate(this.state, updatedData.state)) {
            this.setState(updatedData.state);
        }

        if (ArgAssessor.shouldUpdate(this.zipCode, updatedData.zipCode)) {
            this.setZipCode(updatedData.zipCode);
        }
    }

    /**
     * Returns {@code this} {@code Address} as a string formatted as {@code <Address Line 1>
     *     (Address Line 2), <City>, <State> <Zip>}
     * @return {@code this} {@code Address} as a string formatted as {@code <Address Line 1>
     *     (Address Line 2), <City>, <State> <Zip>}
     */
    public String asFormattedString() {
        StringBuilder formattedString = new StringBuilder();
        formattedString.append(addressLine1);
        if (addressLine2 != null) {
            formattedString.append(" ").append(addressLine2);
        }
        formattedString.append(", ");

        formattedString.append(city);
        formattedString.append(", ");

        formattedString.append(state);
        formattedString.append(" ");
        formattedString.append(zipCode);

        return formattedString.toString();
    }

    /**
     * Removes surrounding whitespace from the provided string
     *
     * @param str the string to remove leading and trailing whitespace from
     * @return the provided string with its leading and trailing whitespace removed
     */
    public static String removeSurroundingWhitespace(String str) {
        return str.stripLeading().stripTrailing();
    }

    /**
     * Returns a blank {@code Address}.
     * @return a blank {@code Address} where all fields are empty strings
     */
    public static Address blank() {
        return new Address("", "", "", "", "");
    }
}
