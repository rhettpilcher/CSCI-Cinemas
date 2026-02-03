package com.csci4050.csci_cinemas.controller;

import com.csci4050.csci_cinemas.configuration.BookingConfig;
import com.csci4050.csci_cinemas.model.data.embeddable.Address;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.util.OrderDetails;
import com.csci4050.csci_cinemas.model.util.OrderDetails.OrderDetailsBuilder;
import com.csci4050.csci_cinemas.model.util.Seat;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.PromotionRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.service.PromotionService;
import com.csci4050.csci_cinemas.service.ShowingService;
import jakarta.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

/**
 * Booking-related webpage requests controller
 */
@Controller
@RequestMapping("/booking")
@SessionAttributes("orderDetails")
public class BookingController {
    private final ShowingRepository showingRepository;
    private final BookingConfig bookingConfig;
    private final ShowingService showingService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserRepository userRepository;
    private final PromotionRepository promotionRepository;
    private final PromotionService promotionService;

    public BookingController(ShowingRepository showingRepository, BookingConfig bookingConfig,
        ShowingService showingService, PaymentMethodRepository paymentMethodRepository,
        UserRepository userRepository, PromotionService promotionService,
        PromotionRepository promotionRepository
    ) {
        this.showingRepository = showingRepository;
        this.bookingConfig = bookingConfig;
        this.showingService = showingService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.userRepository = userRepository;
        this.promotionService = promotionService;
        this.promotionRepository = promotionRepository;
    }

    @GetMapping("/new")
    public String bookMovie(
        Model model,
        @AuthenticationPrincipal User loggedInUser,
        @RequestParam long showingId
    ){
        Optional<Showing> showing = showingRepository.findById(showingId);
        if (showing.isEmpty()) {
            throw new EntityNotFoundException("Showing with ID '" + showingId +
                "' could not be found");
        }

        // Initialize order details
        Booking booking = new Booking();
        booking.setPurchaser(loggedInUser);
        booking.setShowing(showing.get());
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setBillingAddress(new Address());
        paymentMethod.setExpirationDate(1, 2025); // Placeholder
        booking.setPaymentMethod(paymentMethod);

        Promotion promo = new Promotion();
        promo.setPromoCode("");
        booking.setPromotionUsed(promo);

        OrderDetails orderDetails = new OrderDetailsBuilder(booking)
            .setTaxPercent(bookingConfig.getTaxPercent())
            .setServiceFeePercent(bookingConfig.getOnlineServiceFeePercent())
            .setShowDetails(showing.get().getMovie().getTitle(), showing.get().getShowtime()
                .getStart())
            .build();
        model.addAttribute("orderDetails", orderDetails);

        Seat[][] auditoriumSeats = showingService.getAuditoriumSeatsFor(showingId);

        model.addAttribute("showing", showing.get());
        model.addAttribute("auditoriumSeats", auditoriumSeats);

        return "web/booking/book-movie";
    }

    @GetMapping("/pending")
    public String bookMovie(
        Model model,
        @RequestParam long showingId,
        @ModelAttribute("orderDetails") OrderDetails orderDetails
    ) {
        Optional<Showing> showing = showingRepository.findById(showingId);
        if (showing.isEmpty()) {
            throw new EntityNotFoundException("Showing with ID '" + showingId +
                "' could not be found");
        }

        String promoCode = orderDetails.getBooking().getPromotionUsed().getPromoCode();
        boolean isValidPromoCode = !promoCode.isEmpty() && promotionService.isValidPromoCode(promoCode, showing.get().getMovie().getId());
        if (!promoCode.isEmpty() && isValidPromoCode) {
            Optional<Promotion> promoUsed = promotionRepository.findByPromoCode(promoCode);
            orderDetails.getBooking().setPromotionUsed(promoUsed.get()); // Since code is valid, guaranteed to have
        } else {
            Promotion promo = new Promotion();
            promo.setPromoCode("");
            orderDetails.getBooking().setPromotionUsed(promo);
            model.addAttribute("invalidPromoCode", true);
        }
        model.addAttribute("orderDetails", orderDetails);

        Seat[][] auditoriumSeats = showingService.getAuditoriumSeatsFor(showingId);

        model.addAttribute("showing", showing.get());
        model.addAttribute("auditoriumSeats", auditoriumSeats);

        return "web/booking/book-movie";
    }

    @GetMapping("/select-payment-method")
    public String selectPaymentMethod(
        Model model,
        @AuthenticationPrincipal User loggedInUser,
        @ModelAttribute("orderDetails") OrderDetails orderDetails,
        @RequestParam(required = false) String view
    ){
        Optional<User> optionalUser = userRepository.findById(loggedInUser.getId());
        User completeUser = optionalUser.orElseThrow();
        List<PaymentMethod> paymentMethods = paymentMethodRepository
            .findAllActiveForUser(loggedInUser.getId());
        completeUser.setPaymentMethods(new HashSet<>(paymentMethods));

        String resolvedView;

        if (paymentMethods.isEmpty()) {
            resolvedView = "new"; 
        } else {
            resolvedView = (view == null) ? "saved" : view;
        }

        model.addAttribute("view", resolvedView);

        model.addAttribute("user", completeUser);
        model.addAttribute("orderDetails", orderDetails);
        return "web/booking/select-payment-method";
    }

    @GetMapping("/confirmation")
    public String bookingConfirmation(
        Model model,
        SessionStatus status,
        @ModelAttribute("orderDetails") OrderDetails orderDetails
    ) {
        model.addAttribute("orderDetails", orderDetails);
        status.setComplete();
        return "web/booking/booking-confirmation";
    }
}
