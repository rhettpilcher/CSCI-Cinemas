package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.configuration.BookingConfig;
import com.csci4050.csci_cinemas.model.data.embeddable.AgeGroup;
import com.csci4050.csci_cinemas.model.data.embeddable.SeatLocation;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.data.entity.Ticket;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.util.OrderDetails;
import com.csci4050.csci_cinemas.model.util.OrderDetails.OrderDetailsBuilder;
import com.csci4050.csci_cinemas.repository.BookingRepository;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.PromotionRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import com.csci4050.csci_cinemas.repository.TicketRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

/**
 * Handles booking activities
 */
@Service
public class BookingService {
    private final Logger logger = LoggerFactory.getLogger(BookingService.class);

    // Injected dependencies
    private final SpringTemplateEngine templateEngine;
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final ShowingRepository showingRepository;
    private final UserRepository userRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PromotionRepository promotionRepository;
    private final EmailService emailService;
    private final BookingConfig bookingConfig;
    private final PromotionService promotionService;

    /**
     * Injection-ready {@code BookingService} constructor.
     */
    public BookingService(SpringTemplateEngine templateEngine, BookingRepository bookingRepository,
        TicketRepository ticketRepository, EmailService emailService, BookingConfig bookingConfig,
        ShowingRepository showingRepository, PromotionService promotionService, UserRepository userRepository,
        PaymentMethodRepository paymentMethodRepository, PromotionRepository promotionRepository) {
        this.templateEngine = templateEngine;
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.showingRepository = showingRepository;
        this.emailService = emailService;
        this.bookingConfig = bookingConfig;
        this.promotionService = promotionService;
        this.userRepository = userRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.promotionRepository = promotionRepository;
    }

    /**
     * Validates the provided order details.
     *
     * @param orderDetails the order details to validate
     * @param savePaymentMethod whether the included payment method is intended to be saved (and
     *                          therefore should be validated)
     * @param isExistingCard whether the included payment method is an existing card
     *
     * @throws IllegalStateException if the number of selected seats in the showing's auditorium
     * doesn't align with the desired amount to purchase, the number of selected seats causes the
     * auditorium to exceed its capacity, or the selected seats do not exist
     * @throws EntityNotFoundException if a showing could not be found for the provided
     * {@code showingId}
     * @throws IllegalArgumentException if any number of tickets is negative or the promo code
     * is not valid
     */
    public void validateOrderDetails(OrderDetails orderDetails, boolean savePaymentMethod,
        boolean isExistingCard)
        throws IllegalStateException, EntityNotFoundException, IllegalArgumentException
    {
        Booking booking = orderDetails.getBooking();

        // Validate showing existence
        Optional<Showing> possibleShowing = showingRepository.findById(
            orderDetails.getBooking().getShowing().getId());
        if (possibleShowing.isEmpty()) {
            throw new EntityNotFoundException("Showing with ID '" +
                orderDetails.getBooking().getShowing().getId() + "' could not be found");
        }

        Showing showing = possibleShowing.get();

        // Validate showing accessibility
        if (showing.isArchived()) {
            throw new IllegalArgumentException("Showing with ID '" +
                orderDetails.getBooking().getShowing().getId() + "' no longer exists");
        }

        // Validate ticket counts
        if (orderDetails.getNumChildTickets() < 0 ||
            orderDetails.getNumAdultTickets() < 0 ||
            orderDetails.getNumSeniorTickets() < 0
        ) {
            throw new IllegalArgumentException("Invalid number of tickets");
        }

        // Validate auditorium has capacity for number of tickets
        int totalTicketCount = orderDetails.getNumChildTickets() +
            orderDetails.getNumAdultTickets() +
            orderDetails.getNumSeniorTickets();
        int remainingCapacity = showing.getRemainingCapacity();
        if (remainingCapacity < totalTicketCount) {
            throw new IllegalStateException("Number of tickets (" + totalTicketCount +
                ") exceeds remaining capacity of auditorium (" + remainingCapacity + ")");
        }

        // Validate each seat coord's existence
        List<SeatLocation> seatLocations = new ArrayList<>();
        for (String seatLabel : orderDetails.getSeats()) {
            seatLocations.add(showing.getAuditorium().getSeatLocation(seatLabel));
        }

        // Validate each seat coord is vacant
        for (SeatLocation seatCoord : seatLocations) {
            int seatRow = seatCoord.getSeatRow();
            int seatCol = seatCoord.getSeatCol();
            if (!showing.getSeatVacancies()[seatRow][seatCol]) {
                throw new IllegalStateException("Seat " + showing.getAuditorium()
                    .getSeats()[seatRow][seatCol] + " is already occupied");
            }
        }

        // Validate number of seat coords == total ticket count
        if (seatLocations.size() != totalTicketCount) {
            throw new IllegalStateException("Number of tickets to purchase (" + totalTicketCount +
                ") does not match number of selected seats (" + seatLocations.size() + ")");
        }

        // Validate promo
        if (!booking.getPromotionUsed().getPromoCode().equals("") &&
            !promotionService.isValidPromoCode(booking.getPromotionUsed().getPromoCode(),
                showing.getMovie().getId())
        ) {
            throw new IllegalArgumentException("Invalid promo code");
        }

        // Validate the user and payment method's existence
        Optional<User> user = userRepository.findById(booking.getPurchaser().getId());
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + booking.getPurchaser().getId() +
                "' could not be found");
        }

        if (!savePaymentMethod && isExistingCard) {
            Optional<PaymentMethod> paymentMethod = paymentMethodRepository.findById(
                booking.getPaymentMethod().getId());
            if (paymentMethod.isEmpty()) {
                throw new EntityNotFoundException("Payment method with ID '" +
                    booking.getPaymentMethod().getId() + "' could not be found");
            }

            // Ensure the payment method is the user's
            if (paymentMethod.get().getCardholder().getId() != user.get().getId()) {
                throw new IllegalStateException("Payment method with ID '" +
                    booking.getPaymentMethod().getId() + "' does not belong to user '" +
                    user.get().getId() + "'");
            }

            // Ensure the payment method is not expired
            if (paymentMethod.get().isExpired()) {
                throw new IllegalStateException("Payment method with ID '" +
                    booking.getPaymentMethod().getId() + "' has expired");
            }
        }
    }

    /**
     * Creates and persists a new {@link Booking} provided the given order details.
     *
     * @param orderDetails the order details to use to create the {@link Booking}
     * @param savePaymentMethod whether to save the provided payment method
     * @param isExistingCard whether the provided payment method is an existing card
     *
     * @return the ID of the created {@link Booking} instance
     *
     * @throws IllegalStateException if...
     * <ul>
     *     <li>The number of selected seats in the showing's auditorium doesn't align with the
     *     desired amount to purchase</li>
     *     <li>The number of selected seats causes the auditorium to exceed its capacity</li>
     *     <li>The selected seats do not exist</li>
     *     <li>The selected seats are already occupied</li>
     *     <li>The selected payment method is expired</li>
     *     <li>The selected payment does not belong to the user</li>
     * </ul>
     * @throws EntityNotFoundException if...
     * <ul>
     *     <li>A user could not be found with the provided {@code userId}</li>
     *     <li>A showing could not be found for the provided {@code showingId}</li>
     *     <li>A payment method could not be found with the provided {@code paymentMethodId}</li>
     *     <li>A </li>
     * </ul>
     * @throws IllegalArgumentException if...
     * <ul>
     *     <li>Any number of tickets is negative</li>
     *     <li>The promo code is not valid</li>
     * </ul>
     */
    public long createBooking(OrderDetails orderDetails, boolean savePaymentMethod, boolean isExistingCard)
        throws IllegalStateException, EntityNotFoundException, IllegalArgumentException
    {
        // Validate booking details
        validateOrderDetails(orderDetails, savePaymentMethod, isExistingCard);
        Booking booking = orderDetails.getBooking();

        // Get the actual payment method details, if it's an existing method
        if (isExistingCard) {
            Optional<PaymentMethod> paymentMethod = paymentMethodRepository.findById(booking.getPaymentMethod().getId());
            if (paymentMethod.isEmpty()) {
                throw new EntityNotFoundException("Payment method with ID '" + booking.getPaymentMethod().getId() + "' could not be found");
            }
            orderDetails.getBooking().setPaymentMethod(paymentMethod.get());
        }

        // Save the created payment method as temporary
        if (!isExistingCard && !savePaymentMethod) {
            PaymentMethod tempPaymentMethod = booking.getPaymentMethod();
            tempPaymentMethod.setCardholder(booking.getPurchaser());
            tempPaymentMethod.setArchived(true);
            paymentMethodRepository.save(booking.getPaymentMethod());
        } else if (!isExistingCard) { // Save the created payment method as permanent
            PaymentMethod tempPaymentMethod = booking.getPaymentMethod();
            tempPaymentMethod.setCardholder(booking.getPurchaser());
            paymentMethodRepository.save(booking.getPaymentMethod());
        }

        // Create the booking
        // Above validation ensures these guys exist
        Showing showing = showingRepository.findById(booking.getShowing().getId()).get();
        booking.setShowing(showing);

        Promotion providedPromo = booking.getPromotionUsed();
        if (providedPromo != null && ArgAssessor.isValue(providedPromo.getPromoCode())) {
            Promotion promotion = promotionRepository.findByPromoCode(
                booking.getPromotionUsed().getPromoCode()).get();
            booking.setPromotionUsed(promotion);
        } else {
            booking.setPromotionUsed(null);
        }

        bookingRepository.save(booking);

        // Create each ticket
        List<AgeGroup> ageGroups = new ArrayList<>();
        for (int i = 0; i < orderDetails.getNumChildTickets(); i++) {
            ageGroups.add(AgeGroup.CHILD);
        }
        for (int i = 0; i < orderDetails.getNumAdultTickets(); i++) {
            ageGroups.add(AgeGroup.ADULT);
        }
        for (int i = 0; i < orderDetails.getNumSeniorTickets(); i++) {
            ageGroups.add(AgeGroup.SENIOR);
        }

        List<Ticket> tickets = new ArrayList<>();
        for (String seatLabel : orderDetails.getSeats()) {
            SeatLocation seatCoord = showing.getAuditorium().getSeatLocation(seatLabel);
            Ticket ticket = new Ticket(
                booking, ageGroups.removeFirst(), seatCoord
            );
            tickets.add(ticket);
            showing.getSeatVacancies()[seatCoord.getSeatRow()][seatCoord.getSeatCol()] = false;
        }

        showingRepository.save(showing);
        ticketRepository.saveAll(tickets);

        try {
            sendBookingConfirmationEmail(booking.getId());
        } catch (Exception e) {
            // Ignore, nothing we can do at this point anymore
        }
        return booking.getId();
    }

    /**
     * Archives the specified booking and all its tickets
     * @param bookingId the ID of the {@link Booking} to archive
     *
     * @throws EntityNotFoundException if a {@code Booking} could not be found with ID
     * {@code bookingId}
     */
    @Transactional
    public void archiveBooking(long bookingId) {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isEmpty()) {
            throw new EntityNotFoundException("Booking with ID '" + bookingId + "' could not be found");
        }

        Booking archivedBooking = booking.get();

        // Archive all tickets
        for (Ticket ticket : archivedBooking.getTickets()) {
            ticket.setArchived(true);
            ticketRepository.save(ticket);
        }

        archivedBooking.setArchived(true);
        bookingRepository.save(archivedBooking);

        try {
            sendBookingCancellationEmail(bookingId);
        } catch (MessagingException me) {
            // ignore - cancellation email success isn't critical
        }

    }

    /**
     * Sends a cancellation email for the specified booking.
     *
     * @param bookingId the ID of the booking to send a cancellation email for
     *
     * @throws MessagingException if the email failed to send
     * @throws EntityNotFoundException if a booking with ID {@code bookingId} couldn't be found
     */
    public void sendBookingCancellationEmail(long bookingId) throws MessagingException,
        EntityNotFoundException {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isEmpty()) {
            throw new EntityNotFoundException("Booking with ID '" + bookingId +
                "' could not be found");
        }

        // Prepare the cancellation email
        Context ctx = new Context();
        ctx.setVariable("showing", booking.get().getShowing());
        String subject = "Your Showing has been Cancelled";

        OrderDetails orderDetails = buildOrderDetailsFrom(booking.get());
        ctx.setVariable("orderDetails", orderDetails);
        String htmlBody = templateEngine.process("email/showing-cancellation.html", ctx);

        // Send the email
        String[] recipient = {booking.get().getPurchaser().getEmailAddress()};
        emailService.sendHtmlEmail(recipient, subject, htmlBody);
    }

    /**
     * Sends a booking confirmation email for the provided {@code bookingId} to the user who made
     * the booking.
     *
     * @param bookingId the ID of the {@link Booking} to send an email confirmation for
     *
     * @throws MessagingException if the email failed to send
     * @throws EntityNotFoundException if a booking with ID {@code bookingId} couldn't be found
     */
    public void sendBookingConfirmationEmail(long bookingId) throws MessagingException,
        EntityNotFoundException {
        Optional<Booking> booking = bookingRepository.findById(bookingId);
        if (booking.isEmpty()) {
            logger.trace("Booking confirmation email aborted: " +
                "A booking with ID {} does not exist", bookingId);
            throw new EntityNotFoundException("Booking with ID " + bookingId + " does not exist");
        }

        // Get the address of the recipient
        String[] recipient = {booking.get().getPurchaser().getEmailAddress()};
        OrderDetails orderDetails = buildOrderDetailsFrom(booking.get());

        Context ctx = new Context();
        ctx.setVariable("orderDetails", orderDetails);
        String htmlBody = templateEngine.process("email/booking-confirmation.html", ctx);
        String subject = "Order Confirmation #" + booking.get().getId();

        // Send the email
        emailService.sendHtmlEmail(recipient, subject, htmlBody);
    }

    /**
     * Builds an {@link OrderDetails} object from the provided {@link Booking}.
     *
     * @param booking the {@code Booking} to build an {@code OrderDetails} object from
     * @return an {@code OrderDetails} object encapsulating the provided {@code Booking} with
     * relevant order data bundled in
     */
    public OrderDetails buildOrderDetailsFrom(Booking booking) {
        int numChildTix = ticketRepository.countAllChildForBooking(booking.getId());
        int numAdultTix = ticketRepository.countAllAdultForBooking(booking.getId());
        int numSeniorTix = ticketRepository.countAllSeniorForBooking(booking.getId());

        // Get the list of seat labels
        List<String> seatLabels = new ArrayList<>();

        for (Ticket ticket : booking.getTickets()) {
            seatLabels.add(ticket.getSeatLabel());
        }

        return new OrderDetailsBuilder(booking)
            .setSeats(seatLabels)
            .setShowDetails(booking.getShowing().getMovie().getTitle(),
                booking.getShowing().getShowtime().getStart())
            .setTicketCounts(numChildTix, numAdultTix, numSeniorTix)
            .setTaxPercent(bookingConfig.getTaxPercent())
            .setServiceFeePercent(bookingConfig.getOnlineServiceFeePercent())
            .build();
    }

    /**
     * Builds a list of {@link OrderDetails} objects from the provided list of {@link Booking}s.
     * @param bookings the list of {@code Booking}s to build {@code OrderDetails} objects from
     * @return a list of {@code OrderDetails} objects encapsulating the provided list of
     * {@code Booking}s with relevant order data bundled in
     */
    public List<OrderDetails> buildOrderDetailsFrom(List<Booking> bookings) {
        List<OrderDetails> orderDetails = new ArrayList<>();
        for (Booking booking : bookings) {
            orderDetails.add(buildOrderDetailsFrom(booking));
        }

        return orderDetails;
    }
}
