package com.csci4050.csci_cinemas.controller;

import com.csci4050.csci_cinemas.configuration.UserConfig;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.util.OrderDetails;
import com.csci4050.csci_cinemas.repository.BookingRepository;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.service.BookingService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Account-related webpage requests controller
 */
@Controller
@RequestMapping("/account")
public class AccountController {
    // Injected dependencies
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final UserConfig userConfig;

    /**
     * Injection-ready {@code AccountController} constructor
     */
    public AccountController(UserRepository userRepository, BookingRepository bookingRepository,
        BookingService bookingService, PaymentMethodRepository paymentMethodRepository,
        UserConfig userConfig
    ){
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.userConfig = userConfig;
    }

    @GetMapping("/create")
    public String createAccount(Model model){
        return "web/account/create-account";
    }

    @GetMapping("/verify")
    public String enterVerificationCode(
        Model model,
        @AuthenticationPrincipal User loggedInUser,
        @RequestParam(required = false) Boolean invalidCode,
        @RequestParam(required = false) Boolean codeResent,
        @RequestParam(required = false) Boolean wait
    ){
        if (invalidCode == null) {
            invalidCode = false;
        }
        if (codeResent == null) {
            codeResent = false;
        }
        if (wait == null) {
            wait = false;
        }

        model.addAttribute("validFor", userConfig.getMaxVerificationCodeValidMins());
        model.addAttribute("cooldown", userConfig.getMinVerificationCooldownMins());
        model.addAttribute("sentTo", loggedInUser.getEmailAddress());
        model.addAttribute("invalidCode", invalidCode);
        model.addAttribute("codeResent", codeResent);
        model.addAttribute("wait", wait);
        return "web/account/enter-verification-code";
    }

    @GetMapping("/login")
    public String login(
        Model model,
        @RequestParam(required = false) Boolean retry,
        @RequestParam(required = false) Boolean disabled
    ){
        model.addAttribute("isRetry", retry != null ? retry : false);
        model.addAttribute("isDisabled", disabled != null ? disabled : false);
        return "web/account/login";
    }

    @GetMapping("/profile")
    public String profile(
        @AuthenticationPrincipal User user, Model model,
        @RequestParam(required = false) String view
    ){
        // Existence guaranteed since we're past the auth stage
        user = userRepository.findById(user.getId()).get(); // So we have the one managed by JPA

        model.addAttribute("user", user);

        // Get the booking data
        List<Booking> userBookings = bookingRepository.findAllForUser(user.getId());
        List<OrderDetails> orderDetails = bookingService.buildOrderDetailsFrom(userBookings);
        model.addAttribute("orders", orderDetails);

        // Display the correct page section
        if (view == null || view.equals("profile")) {
            model.addAttribute("view", "profile");
        } else {
            model.addAttribute("view", "history");
        }

        // Get only the unarchived (active) payment methods to display
        List<PaymentMethod> activePms = paymentMethodRepository.findAllActiveForUser(user.getId());
        model.addAttribute("paymentMethods", activePms);

        // Initialize a new payment method to be added
        PaymentMethod newPaymentMethod = new PaymentMethod();
        model.addAttribute("newPaymentMethod", newPaymentMethod);

        return "web/account/profile";
    }


    @GetMapping("/reset-password")
    public String resetPassword(
        Model model,
        @RequestParam(required = false) boolean sent,
        @RequestParam(required = false) boolean wait
    ) {
        model.addAttribute("sent", sent);
        model.addAttribute("wait", wait);
        return "web/account/start-password-reset";
    }

    @GetMapping("/update-password")
    public String updatePassword() {
        return "web/account/update-password";
    }

    @GetMapping("/reset-password/set-new")
    public String setNewPassword(
        Model model,
        @RequestParam String resetToken,
        @RequestParam(required = false) boolean pwsMatch,
        @RequestParam(required = false) boolean valid
    ){
        return "web/account/set-new-password";
    }

    @GetMapping("/reset-password/success")
    public String resetPasswordSuccess() {
        return "web/account/password-reset-successful";
    }

    @GetMapping("/verification-successful")
    public String verificationSuccessful(Model model){
        return "web/account/verification-successful";
    }

    @GetMapping("/deleted")
    public String verificationSuccessful(){
        return "web/account/deletion-successful";
    }
}
