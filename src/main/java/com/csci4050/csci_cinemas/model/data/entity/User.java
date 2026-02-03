package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.model.data.constraint.StrongPassword;
import com.csci4050.csci_cinemas.model.data.converter.StringCryptoConverter;
import com.csci4050.csci_cinemas.model.data.embeddable.Address;
import com.csci4050.csci_cinemas.model.data.embeddable.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.KeywordField;
import org.hibernate.validator.constraints.Length;
import org.springframework.lang.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * A single user/account/person
 */
@Entity
@Indexed
@Table(name = "users")
public class User extends BaseCsciCinemasEntity implements UserDetails {
    /**
     * The default role assigned to users, if a role is not specified at
     * instantiation
     */
    public static final UserRole DEFAULT_ROLE = UserRole.DEFAULT;

    /**
     * The default promo enrollment status assigned to users, if one isn't specified
     * at
     * instantiation
     */
    public static final boolean DEFAULT_PROMO_ENROLLMENT = false;

    /**
     * The maximum number of payment methods that can be associated with a single
     * user
     */
    public static final int MAX_ACTIVE_PAYMENT_METHODS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private long id;

    /**
     * The full name of the user. Normalized by
     * {@link #removeSurroundingWhitespace}.
     */
    @Column(nullable = false)
    @Length(max = 64)
    @Convert(converter = StringCryptoConverter.class)
    @FullTextField
    private String name;

    /**
     * The password to the user's account
     */
    @Column(nullable = false)
    @Length(max = 64)
    @StrongPassword
    private String password;

    /**
     * The user's email address. Normalized by {@link #removeSurroundingWhitespace}.
     */
    @Column(nullable = false)
    @Length(max = 64)
    @Email
    @KeywordField
    private String emailAddress;

    /**
     * The phone number associated with the user. Normalized by
     * {@link #normalizePhoneNumber}.
     */
    @Column(nullable = false)
    @Length(max = 32)
    @Pattern(regexp = "^\\d{10,11}$")
    @Convert(converter = StringCryptoConverter.class)
    @KeywordField
    private String phoneNumber;

    /**
     * The system role number of the user. The higher the number, the more
     * privileged they are.
     * Users with a role number of 0 (DEFAULT) are regular users.
     *
     * @see UserRole
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    /**
     * Whether the user is enrolled in promotional messaging
     */
    @Column(nullable = false)
    private boolean enrolledInPromos = false;

    /**
     * The home address of the user
     */
    @Embedded
    private Address homeAddress;

    /**
     * Whether the user has been suspended by an admin.
     */
    @Column(nullable = false)
    private boolean suspended = false;

    /**
     * The user's {@link PaymentMethod}s, with a maximum of
     * {@link #MAX_ACTIVE_PAYMENT_METHODS}
     * associated with the account at one time
     */
    @OneToMany(mappedBy = "cardholder")
    private Set<PaymentMethod> paymentMethods;

    /**
     * The {@link Booking}s the user has made
     */
    @OneToMany(mappedBy = "purchaser")
    private List<Booking> bookings;

    /**
     * The {@link Review}s the user has made on movies
     */
    @OneToMany(mappedBy = "author")
    private List<Review> authoredReviews;

    /**
     * Instantiates an uninitialized {@code User}.
     */
    public User() {
    }

    /**
     * Instantiates a {@code User} with the fields provided by the
     * {@link UserBuilder}.
     *
     * @param builder the {@link UserBuilder} to pull fields from
     */
    private User(UserBuilder builder) {
        this.name = builder.bName;
        this.password = builder.bPassword;
        this.emailAddress = builder.bEmailAddress;
        this.phoneNumber = builder.bPhoneNumber;
        this.role = builder.bRole;
        this.enrolledInPromos = builder.bEnrolledInPromos;
        this.homeAddress = builder.bHomeAddress;
        this.suspended = builder.bSuspended;
        this.paymentMethods = builder.bPaymentMethods;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = removeSurroundingWhitespace(name);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(role);
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return emailAddress;
    }

    @Override
    public boolean isEnabled() {
        return !suspended && !isArchived();
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = normalizePhoneNumber(phoneNumber);
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public boolean isEnrolledInPromos() {
        return enrolledInPromos;
    }

    public void setEnrolledInPromos(boolean enrolledInPromos) {
        this.enrolledInPromos = enrolledInPromos;
    }

    public Address getHomeAddress() {
        return homeAddress;
    }

    public void setHomeAddress(Address homeAddress) {
        this.homeAddress = homeAddress;
    }

    public boolean isSuspended() {
        return suspended;
    }

    public void setSuspended(boolean suspended) {
        this.suspended = suspended;
    }

    public Set<PaymentMethod> getPaymentMethods() {
        return paymentMethods;
    }

    public void clearPaymentMethods() {
        paymentMethods.clear();
    }

    public void addPaymentMethod(PaymentMethod paymentMethod) {
        paymentMethods.add(paymentMethod);
    }

    /**
     * Updates the mutable information of {@code this} {@code User} to any of the
     * provided non-null
     * values in {@code updatedData}.
     *
     * @param updatedData the updated data to use when updating {@code this}
     *                    {@code User}
     *
     * @throws IllegalArgumentException if {@code updatedData}'s address contains
     *                                  incomplete home
     *                                  address data when the current address is
     *                                  blank
     * @return a {@code List} of {@code String}s indicating what fields were updated
     */
    public List<String> updateWith(User updatedData) {
        List<String> updatedFields = new ArrayList<>();
        if (ArgAssessor.shouldUpdate(this.name, updatedData.name)) {
            this.setName(updatedData.name);
            updatedFields.add("Name");
        }

        if (ArgAssessor.shouldUpdate(this.phoneNumber, updatedData.phoneNumber)) {
            this.setPhoneNumber(updatedData.phoneNumber);
            updatedFields.add("Phone Number");
        }

        if (ArgAssessor.isValue(updatedData.password)) { // No reason to compare hash, so just check val
            this.setPassword(updatedData.password);
            updatedFields.add("Password");
        }

        if (this.enrolledInPromos != updatedData.enrolledInPromos) {
            updatedFields.add("Promotions Enrollment");
        }
        this.setEnrolledInPromos(updatedData.enrolledInPromos);

        Address updatedAddress = updatedData.getHomeAddress();
        Address currentAddress = this.getHomeAddress();

        if (updatedAddress != null && ArgAssessor.allAreBlank(
                updatedAddress.getAddressLine1(), updatedAddress.getAddressLine2(),
                updatedAddress.getCity(), updatedAddress.getState(), updatedAddress.getZipCode())) { // Remove address
            this.setHomeAddress(Address.blank());
            updatedFields.add("Home Address");
        } else if ( // Require complete address because adding it anew
        ArgAssessor.allAreBlank(
                currentAddress.getAddressLine1(), currentAddress.getAddressLine2(),
                currentAddress.getCity(), currentAddress.getState(), currentAddress.getZipCode()) &&
                !ArgAssessor.allAreValues(
                        updatedAddress.getAddressLine1(), updatedAddress.getCity(),
                        updatedAddress.getState(), updatedAddress.getZipCode())) {
            throw new IllegalArgumentException("Cannot add new, incomplete address to user");
        } else if (ArgAssessor.shouldUpdate(
            currentAddress.getAddressLine1(), updatedAddress.getAddressLine1(),
            currentAddress.getAddressLine2(), updatedAddress.getAddressLine2(),
            currentAddress.getCity(), updatedAddress.getCity(),
            currentAddress.getState(), updatedAddress.getState(),
            currentAddress.getZipCode(), updatedAddress.getZipCode()
        )) {
            this.getHomeAddress().update(updatedAddress);
            updatedFields.add("Home Address");
        }

        this.setSuspended(updatedData.isSuspended());

        if (this.role != updatedData.getRole()) {
            updatedFields.add("System Role");
        }
        this.setRole(updatedData.getRole());

        return updatedFields;
    }

    /**
     * Updates the status of {@code this} {@code User} to any of the provided
     * non-null values.
     *
     * @param isSuspended if provided, the new suspended status to change to
     * @param isAdmin     if provided, the new admin status to change to
     */
    public void updateStatus(@Nullable Boolean isSuspended, @Nullable Boolean isAdmin) {
        if (isSuspended != null) {
            this.suspended = isSuspended;
        }

        if (isAdmin != null) {
            if (isAdmin) {
                this.role = UserRole.ADMIN;
            } else {
                this.role = UserRole.DEFAULT;
            }
        }
    }

    /**
     * Adds the provided {@link PaymentMethod}s to {@code this} {@link User}'s
     * existing list.
     *
     * @param paymentMethods the {@link PaymentMethod}s to add to {@code this}
     *                       {@link User}
     * @throws IllegalArgumentException if the number of active payments post-add
     *                                  exceeds
     *                                  {@link #MAX_ACTIVE_PAYMENT_METHODS}
     */
    public void addPaymentMethods(Set<PaymentMethod> paymentMethods) throws IllegalArgumentException {
        int currentActiveMethods = this.getUnarchivedPaymentMethodsCount();
        int numActiveMethodsToAdd = countUnarchivedPaymentMethods(paymentMethods);

        // Block adding more payment methods than permitted
        if ((numActiveMethodsToAdd + currentActiveMethods) > User.MAX_ACTIVE_PAYMENT_METHODS) {
            throw new IllegalStateException("Active payment methods exceeds maximum (" +
                    User.MAX_ACTIVE_PAYMENT_METHODS + ")");
        }

        // Final safety before adding
        assert this.paymentMethods != null;
        this.paymentMethods.addAll(paymentMethods);
    }

    /**
     * Sets {@code this} {@code User}'s payment methods to the provided list,
     * overwriting all
     * existing ones
     *
     * @param paymentMethods the {@link PaymentMethod}s to overwrite {@code this}
     *                       {@link User}'s
     *                       with
     * @throws IllegalArgumentException if the number of active payments post-add
     *                                  exceeds
     *                                  {@link #MAX_ACTIVE_PAYMENT_METHODS}
     */
    public void setPaymentMethods(Set<PaymentMethod> paymentMethods) throws IllegalArgumentException {
        this.paymentMethods.clear();
        this.paymentMethods.addAll(paymentMethods);
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public List<Review> getAuthoredReviews() {
        return authoredReviews;
    }

    public void setAuthoredReviews(
            List<Review> authoredReviews) {
        this.authoredReviews = authoredReviews;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = removeSurroundingWhitespace(emailAddress);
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
     * Normalizes the provided phone number by removing whitespace and non-digit
     * characters.
     *
     * @param phoneNumber the phone number to normalize
     * @return the normalized phone number
     */
    public static String normalizePhoneNumber(String phoneNumber) {
        return phoneNumber.stripLeading().stripTrailing().replaceAll("\\D", "");
    }

    /**
     * Gets {@code this} {@code User}'s phone number as a string formatted as
     * {@code +# (###)-###-###}, with the country code included only if the phone
     * number has it
     * 
     * @return {@code this} {@code User}'s phone number as a string formatted as
     *         {@code +# (###)-###-###}, with the country code included only if the
     *         phone number has it
     */
    public String getFormattedPhoneNumber() {
        String fmtPhoneNumber = "";
        int offset = 0;
        if (this.phoneNumber.length() == 11) {
            fmtPhoneNumber += "+" + phoneNumber.charAt(0);
            offset = 1;
        }

        fmtPhoneNumber += " (" + phoneNumber.substring(offset, offset + 3) + ")-";
        fmtPhoneNumber += phoneNumber.substring(offset + 4, offset + 7) + "-";
        fmtPhoneNumber += phoneNumber.substring(offset + 8);

        return fmtPhoneNumber;
    }

    /**
     * Gets the number of unarchived ("active") payment methods {@code this}
     * {@code User} has
     * 
     * @return the number of payment methods {@code this} {@code User} has that are
     *         not archived
     */
    public int getUnarchivedPaymentMethodsCount() {
        return countUnarchivedPaymentMethods(this.paymentMethods);
    }

    /**
     * Gets the number of unarchived ("active") payment methods in the provided set
     * 
     * @param paymentMethods the payment methods to look through
     * 
     * @return the number of payment methods that are not archived
     */
    private static int countUnarchivedPaymentMethods(Set<PaymentMethod> paymentMethods) {
        int currentActivePaymentMethods = 0;

        if (paymentMethods != null) {
            for (PaymentMethod paymentMethod : paymentMethods) {
                if (!paymentMethod.isArchived()) {
                    currentActivePaymentMethods++;
                }
            }
        }

        return currentActivePaymentMethods;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return id == user.id; // or username, depending on your needs
    }

    @Override
    public int hashCode() {
        return Objects.hash(id); // or username
    }

    /**
     * Builder for {@link User}s
     */
    public static class UserBuilder {
        private final String bName;
        private final String bPassword;
        private final String bEmailAddress;
        private final String bPhoneNumber;
        private UserRole bRole;
        private boolean bEnrolledInPromos;
        private Address bHomeAddress;
        private boolean bSuspended;
        private Set<PaymentMethod> bPaymentMethods;

        /**
         * Initiates a {@code UserBuilder}.
         *
         * @param name         the full name of the user
         * @param password     the password to the user's account
         * @param emailAddress the user's email address
         * @param phoneNumber  the phone number associated with the user
         */
        public UserBuilder(String name, String password, String emailAddress, String phoneNumber) {
            this.bName = removeSurroundingWhitespace(name);
            this.bPassword = password;
            this.bEmailAddress = removeSurroundingWhitespace(emailAddress);
            this.bPhoneNumber = normalizePhoneNumber(phoneNumber);
            this.bRole = DEFAULT_ROLE;
            this.bEnrolledInPromos = User.DEFAULT_PROMO_ENROLLMENT;
        }

        /**
         * Sets the role number of the {@link User} to be built.
         *
         * @param role the system role of the user
         * @return the modified {@code UserBuilder}
         */
        public UserBuilder role(UserRole role) {
            this.bRole = role;
            return this;
        }

        /**
         * Sets the promo enrollment status of the {@link User} to be built.
         *
         * @param enrolledInPromos whether the user is enrolled in promotional messaging
         * @return the modified {@code UserBuilder}
         */
        public UserBuilder enrolledInPromos(boolean enrolledInPromos) {
            this.bEnrolledInPromos = enrolledInPromos;
            return this;
        }

        /**
         * Sets the home address of the {@link User} to be built.
         *
         * @param homeAddress the home address of the user
         * @return the modified {@code UserBuilder}
         */
        public UserBuilder homeAddress(Address homeAddress) {
            this.bHomeAddress = homeAddress;
            return this;
        }

        /**
         * Sets the suspension status of the {@link User} to be built.
         *
         * @param suspended the suspension status of the user
         * @return the modified {@code UserBuilder}
         */
        public UserBuilder suspended(boolean suspended) {
            this.bSuspended = suspended;
            return this;
        }

        /**
         * Adds the {@link PaymentMethod}s of the {@link User} to be built.
         *
         * @param paymentMethods the user's {@link PaymentMethod}s, with a maximum of
         *                       {@link #MAX_ACTIVE_PAYMENT_METHODS} associated with the
         *                       account at one
         *                       time
         *
         * @return the modified {@code UserBuilder}
         * @throws IllegalStateException if the number of {@code paymentMethods} being
         *                               added to the
         *                               user exceeds the
         *                               {@link #MAX_ACTIVE_PAYMENT_METHODS} allowed per
         *                               user
         */
        public UserBuilder addPaymentMethods(Set<PaymentMethod> paymentMethods)
                throws IllegalStateException {

            // If no methods were provided for some reason, don't try adding null to the set
            if (paymentMethods == null) {
                return this;
            }

            // If the payment methods field hasn't been initialized yet (which is likely),
            // default
            // to a count of 0 for safety in the logic below
            int currentPaymentMethodsCount = (this.bPaymentMethods != null) ? this.bPaymentMethods.size() : 0;

            // Block adding more payment methods than permitted
            if ((paymentMethods.size() + currentPaymentMethodsCount) > User.MAX_ACTIVE_PAYMENT_METHODS) {
                throw new IllegalStateException("Payment methods exceeds maximum (" +
                        User.MAX_ACTIVE_PAYMENT_METHODS + ")");
            }

            // Final safety before adding
            if (this.bPaymentMethods == null) {
                this.bPaymentMethods = new HashSet<>();
            }

            this.bPaymentMethods.addAll(paymentMethods);
            return this;
        }

        /**
         * Instantiates a {@link User} with the properties provided to {@code this}
         * {@code UserBuilder}.
         *
         * @return a {@link User} instance with fields initialized to what's been
         *         specified in
         *         {@code this} {@code UserBuilder}
         */
        public User build() {
            return new User(this);
        }
    }
}
