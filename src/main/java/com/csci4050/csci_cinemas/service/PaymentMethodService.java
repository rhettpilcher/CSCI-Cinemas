package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.data.embeddable.Address;
import com.csci4050.csci_cinemas.model.data.embeddable.CardType;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Service;

/**
 * Provides {@link PaymentMethod} procedures
 */
@Service
public class PaymentMethodService {
    // Injected dependencies
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;

    /**
     * Injection-ready {@code PaymentMethodService} constructor.
     */
    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository,
        UserRepository userRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.userRepository = userRepository;
    }

    /**
     * Archives the {@link PaymentMethod} with ID {@code paymentMethodId}.
     *
     * @param paymentMethodId the ID of the {@link PaymentMethod} to archive
     * @throws EntityNotFoundException if a {@link PaymentMethod} with ID {@code paymentMethodId}
     * could not be found
     */
    public void archivePaymentMethod(long paymentMethodId) throws EntityNotFoundException {
        Optional<PaymentMethod> paymentMethod = paymentMethodRepository.findById(paymentMethodId);
        if (paymentMethod.isEmpty()) {
            throw new EntityNotFoundException("Payment method with ID '" + paymentMethodId +
                "' not found");
        }

        PaymentMethod archivedPaymentMethod = paymentMethod.get();
        archivedPaymentMethod.setArchived(true);
        paymentMethodRepository.save(archivedPaymentMethod);
    }

    /**
     * Edits the {@link PaymentMethod} with ID {@code paymentMethodID} with the supplied details.
     *
     * @param paymentMethodId the ID of the {@link PaymentMethod} to edit
     * @param cardNumber the new card number associated with the payment method
     * @param cardType the new type of payment card being created
     * @param expirationMonth the new expiration month of the payment card
     * @param expirationYear the new expiration year of the payment card
     * @param addressLine1 the new first address line of the payment method's billing address
     * @param addressLine2 the new second address line of the payment method's billing address
     * @param city the new city of the payment method's billing address
     * @param state the new state of the payment method's billing address
     * @param zip the new zip code of the payment method's billing address
     *
     * @throws EntityNotFoundException if a payment method with ID {@code paymentMethodId} couldn't
     * be found
     * @throws ConstraintViolationException if the provided payment method details are invalid
     */
    public void editPaymentMethod(
        long paymentMethodId,
        String cardNumber,
        CardType cardType,
        Integer expirationMonth,
        Integer expirationYear,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String zip
    ) throws EntityNotFoundException, ConstraintViolationException {
        Optional<PaymentMethod> paymentMethod = paymentMethodRepository.findById(paymentMethodId);
        if (paymentMethod.isEmpty()) {
            throw new EntityNotFoundException("Payment method with ID '" + paymentMethodId +
                "' could not be found");
        }

        PaymentMethod updatedPm = paymentMethod.get();

        Address updatedAddress = updatedPm.getBillingAddress();
        updatedAddress.update(updatedAddress);

        updatedPm.update(cardNumber, cardType, expirationMonth, expirationYear, updatedAddress);

        paymentMethodRepository.save(updatedPm);
    }

    /**
     * Creates a new {@link PaymentMethod} for the desired user with the supplied details.
     *
     * @param userId the ID of the {@link User} to associate the created {@link PaymentMethod} with
     * @param paymentMethod the new {@link PaymentMethod} to save for the user
     * @param isTemporary whether to mark the created payment method as archived at the get-go
     *
     * @throws IllegalStateException if a user with ID {@code userId} couldn't be found
     * @throws ConstraintViolationException if the provided payment method details are invalid
     */
    public long addPaymentMethod(
        long userId,
        PaymentMethod paymentMethod,
        boolean isTemporary
    ) throws EntityNotFoundException, ConstraintViolationException {
        Optional<User> user = userRepository.findById(userId);

        // Validate user's existence
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' not found");
        }

        User cardholder = user.get();
        paymentMethod.setArchived(isTemporary);
        paymentMethod.setCardholder(cardholder);
        paymentMethodRepository.save(paymentMethod);
        return paymentMethod.getId();
    }
}
