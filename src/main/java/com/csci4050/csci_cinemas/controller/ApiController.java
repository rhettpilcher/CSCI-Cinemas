package com.csci4050.csci_cinemas.controller;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.model.data.embeddable.Address;
import com.csci4050.csci_cinemas.model.data.embeddable.CardType;
import com.csci4050.csci_cinemas.model.data.embeddable.UserRole;
import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.model.data.entity.Review;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.util.OrderDetails;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.ReviewRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.service.AuditoriumService;
import com.csci4050.csci_cinemas.service.BookingService;
import com.csci4050.csci_cinemas.service.MovieService;
import com.csci4050.csci_cinemas.service.PaymentMethodService;
import com.csci4050.csci_cinemas.service.PromotionService;
import com.csci4050.csci_cinemas.service.ReviewService;
import com.csci4050.csci_cinemas.service.ShowingService;
import com.csci4050.csci_cinemas.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

/**
 * Serves API requests
 */
@Controller
@RequestMapping("/api")
@SessionAttributes("orderDetails")
public class ApiController {
    // Injected dependencies
    private final UserService userService;
    private final UserRepository userRepository;
    private final PaymentMethodService paymentMethodService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PasswordEncoder passwordEncoder;
    private final MovieRepository movieRepository;
    private final BookingService bookingService;
    private final ShowingService showingService;
    private final ReviewService reviewService;
    private final ReviewRepository reviewRepository;
    private final PromotionService promotionService;
    private final MovieService movieService;
    private final AuditoriumService auditoriumService;

    private static final ObjectMapper mapper = new ObjectMapper();
    private static boolean mapperInitialized = false;

    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public ApiController(UserService userService, UserRepository userRepository,
            PaymentMethodService paymentMethodService, PaymentMethodRepository paymentMethodRepository,
            PasswordEncoder passwordEncoder, MovieRepository movieRepository,
            BookingService bookingService, ShowingService showingService, ReviewService reviewService,
            ReviewRepository reviewRepository, PromotionService promotionService,
            MovieService movieService, AuditoriumService auditoriumService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.paymentMethodService = paymentMethodService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.passwordEncoder = passwordEncoder;
        this.movieRepository = movieRepository;
        this.bookingService = bookingService;
        this.showingService = showingService;
        this.reviewService = reviewService;
        this.reviewRepository = reviewRepository;
        this.promotionService = promotionService;
        this.movieService = movieService;
        this.auditoriumService = auditoriumService;

        initializeMapper();
    }

    // ACCOUNT

    @PostMapping("/account/create")
    public String createAccount(
            HttpServletRequest request,
            @RequestParam String email,
            @RequestParam String name,
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam(required = false) String hLine1,
            @RequestParam(required = false) String hLine2,
            @RequestParam(required = false) String hCity,
            @RequestParam(required = false) String hState,
            @RequestParam(required = false) String hZip,
            @RequestParam(required = false) String cLine1,
            @RequestParam(required = false) String cLine2,
            @RequestParam(required = false) String cCity,
            @RequestParam(required = false) String cState,
            @RequestParam(required = false) String cZip,
            @RequestParam(required = false) String cNum,
            @RequestParam(required = false) String cType,
            @RequestParam(required = false) Integer cExpMonth,
            @RequestParam(required = false) Integer cExpYear,
            @RequestParam(required = false) Boolean enrolledInPromos) {
        if (enrolledInPromos == null) {
            enrolledInPromos = false;
        }

        // Create home address
        Address homeAddress = null;
        if (ArgAssessor.allAreValues(hLine1, hCity, hState, hZip)) {
            homeAddress = new Address(hLine1, hLine2, hCity, hState, hZip);
        } else {
            homeAddress = Address.blank();
        }

        // Create payment method and billing address
        Address billingAddress = null;
        if (ArgAssessor.allAreValues(cLine1, cCity, cState, cZip)) {
            billingAddress = new Address(cLine1, cLine2, cCity, cState, cZip);
        } else {
            billingAddress = Address.blank();
        }

        CardType cardType = null;
        if (ArgAssessor.isValue(cType)) {
            cardType = CardType.of(cType);
        }

        // Create the payment method, if provided
        PaymentMethod paymentMethod = null;
        boolean addedPaymentMethod = ArgAssessor.isValue(cNum) && billingAddress != null &&
                cardType != null && cExpMonth != null && cExpYear != null;

        if (addedPaymentMethod) {
            paymentMethod = new PaymentMethod(
                    null, cNum, cardType, cExpMonth, cExpYear, billingAddress);
        }

        if (enrolledInPromos == null) {
            enrolledInPromos = false;
        }

        // Persist the user first
        long userId = 0;
        try {
            userId = userService.createUser(name, password, email, phone, homeAddress, paymentMethod, enrolledInPromos);
        } catch (IllegalStateException ise) {
            return "redirect:/error?errorMessage=A%20user%20with%20this%20email%20already%20exists!";
        }

        // Then add the payment method to the user
        if (addedPaymentMethod) {
            paymentMethodService.addPaymentMethod(userId, paymentMethod, false);
        }

        // Finally, initiate verification
        try {
            userService.initiateVerification(userId);
        } catch (MessagingException e) {
            // ignore... can't do anything at this point because retries didn't work
        }

        Optional<User> user = userRepository.findById(userId);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.get(),
                null,
                user.get().getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        securityContextRepository.saveContext(
                SecurityContextHolder.getContext(),
                request,
                null);

        return "redirect:/account/verify";
    }

    @PostMapping("/account/delete")
    public String deleteAccount(HttpServletRequest request,
        @AuthenticationPrincipal User loggedInUser) throws ServletException {
        userService.archiveUser(loggedInUser.getId());
        userService.logoutGlobally(loggedInUser);
        return "redirect:/account/deleted";
    }

    @PostMapping("/account/resend-verification-code")
    public String resendVerification(@AuthenticationPrincipal User loggedInUser) {
        try {
            userService.initiateVerification(loggedInUser.getId());
        } catch (IllegalStateException ise) {
            return "redirect:/account/verify?wait=true";
        } catch (MessagingException me) {
            // ignore... can't do anything at this point if retries didn't work
        }

        return "redirect:/account/verify?codeResent=true";
    }

    @PostMapping("/account/check-verification-code")
    public String checkAccountVerificationCode(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam String code) {
        try {
            userService.verifyUser(loggedInUser.getId(), code);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return "redirect:/account/verify?invalidCode=true";
        }

        return "redirect:/account/verification-successful";
    }

    @PostMapping("/account/edit")
    public String standardEditAccount(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long userId,
            @ModelAttribute User user) {
        if (loggedInUser.getId() != userId) {
            throw new IllegalStateException("Current user is not the one whose account is being edited");
        }

        Optional<User> possibleExistingUser = userRepository.findById(userId);
        if (possibleExistingUser.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        user.setRole(possibleExistingUser.get().getRole());
        user.setSuspended(possibleExistingUser.get().isSuspended());
        user.setArchived(possibleExistingUser.get().isArchived());

        User existingUser = possibleExistingUser.get();
        if (existingUser.isSuspended() != user.isSuspended() || existingUser.getRole() != user.getRole()) {
            throw new IllegalStateException("User cannot change their role or suspension status");
        }
        userService.editUser(userId, user);

        return "redirect:/account/profile#account";
    }

    @PostMapping("/admin/account/edit")
    public String adminEditAccount(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long userId,
            @RequestParam(required = false) boolean isAdmin,
            @ModelAttribute User user) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can edit accounts");
        }

        if (isAdmin) {
            user.setRole(UserRole.ADMIN);
        } else {
            user.setRole(UserRole.DEFAULT);
        }

        userService.editUser(userId, user);
        if (user.isSuspended() || user.isArchived()) {
            userService.logoutGlobally(loggedInUser);
        }

        return "redirect:/admin/dashboard?view=users&selectedUserId=" + userId + "#users";
    }

    @PostMapping("/admin/account/delete")
    public String adminDeleteAccount(
            HttpServletRequest request,
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam Long userId) throws ServletException {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can edit accounts");
        }

        userService.archiveUser(userId);
        userService.logoutGlobally(loggedInUser);

        return "redirect:/admin/dashboard?view=users&deletionSuccessful=true#users";
    }

    @PostMapping("/account/payment-method/new")
    public String addPaymentMethod(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long userId,
            @ModelAttribute PaymentMethod paymentMethod) {
        // Ensure the one adding the method is the future cardholder
        if (loggedInUser.getId() == userId) {
            paymentMethodService.addPaymentMethod(userId, paymentMethod, false);
        }

        return "redirect:/account/profile#payment-methods";
    }

    @PostMapping("api/account/payment-method/edit")
    public String editPaymentMethod(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam PaymentMethod paymentMethod) {
        if (loggedInUser.getId() != paymentMethod.getCardholder().getId()) {
            throw new IllegalStateException("User is not the cardholder of the payment method");
        }

        paymentMethodRepository.save(paymentMethod);
        return "redirect:/account/profile#payment-methods";
    }

    @PostMapping("/account/payment-method/delete")
    public String deletePaymentMethod(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long cardId) {
        // Ensure the one initiating the request is the cardholder
        Optional<PaymentMethod> paymentMethod = paymentMethodRepository.findById(cardId);

        if (paymentMethod.isEmpty()) {
            throw new EntityNotFoundException("PaymentMethod with ID '" + cardId + "' could not be found");
        }

        if (paymentMethod.get().getCardholder().getId() != loggedInUser.getId()) {
            throw new IllegalStateException("User is not the cardholder of the payment method");
        }

        paymentMethodService.archivePaymentMethod(cardId);

        return "redirect:/account/profile#payment-methods";
    }

    @PostMapping("/account/reset-password")
    public String resetPassword(
            @RequestParam String email) {
        String args = "sent=true";
        try {
            String resetToken = userService.initiatePasswordReset(email);
            userService.sendPasswordResetEmail(resetToken);
        } catch (EntityNotFoundException e) {
            // ignore - don't reveal a user doesn't exist for the provided email for
            // security reasons
        } catch (MessagingException me) {
            // ignore... can't do anything at this point because retries didn't work
        } catch (IllegalStateException ise) { // Means we're in a cooldown
            args += "&wait=true";
        }
        return "redirect:/account/reset-password?" + args;
    }

    @PostMapping("/account/reset-password/set-new")
    public String setNewPassword(
            @RequestParam String resetToken,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/account/reset-password/set-new?pwsMatch=" + false;
        }

        String redirection;
        try {
            userService.resetPassword(resetToken, newPassword);
            redirection = "redirect:/account/reset-password/success";
        } catch (Exception e) {
            redirection = "redirect:/account/reset-password/set-new?valid=" + false;
        }

        return redirection;
    }

    @PostMapping("/account/update-password")
    public String updatePassword(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword) {
        if (!passwordEncoder.matches(currentPassword, loggedInUser.getPassword())) {
            return "redirect:/account/update-password?currentPwMatches=" + false;
        }

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/account/update-password?newPwsMatch=" + false;
        }
        userService.updatePassword(loggedInUser.getId(), newPassword);

        return "redirect:/account/profile#account";
    }

    @PostMapping("/account/edit-status")
    public String editAccountStatus(
            @RequestParam long userId,
            @RequestParam(required = false) boolean isSuspended,
            @RequestParam(required = false) boolean isAdmin) {
        userService.editUserStatus(userId, isSuspended, isAdmin);
        return "redirect:/admin/dashboard#users";
    }

    // BOOKINGS

    @GetMapping("/booking/new")
    public String createBooking(
            @AuthenticationPrincipal User loggedInUser,
            @ModelAttribute("orderDetails") OrderDetails orderDetails,
            @RequestParam(required = false) Boolean save,
            @RequestParam(required = false) Boolean existingCard) {
        if (loggedInUser.getId() != orderDetails.getBooking().getPurchaser().getId()) {
            throw new IllegalStateException("Logged in user is not the purchaser of the booking");
        }

        if (save == null) {
            save = false;
        }

        if (existingCard == null) {
            existingCard = false;
        }

        bookingService.createBooking(orderDetails, save, existingCard);
        return "redirect:/booking/confirmation";
    }

    // REVIEWS

    @PostMapping("/movie/review/new")
    public String newReview(
            @AuthenticationPrincipal User loggedInUser,
            @ModelAttribute Review newReview,
            @RequestParam long movieId) {
        newReview = reviewService.createReview(newReview, movieId, loggedInUser.getId());
        return "redirect:/movie/details?movieId=" + newReview.getMovie().getId() + "#reviews";
    }

    @PostMapping("/movie/review/edit")
    public String editReview(
            @AuthenticationPrincipal User loggedInUser,
            @ModelAttribute Review editedReview,
            @RequestParam long movieId) {
        Optional<Review> review = reviewRepository.findUserReviewFor(movieId, loggedInUser.getId());
        if (review.isEmpty()) {
            throw new EntityNotFoundException("Review with ID '" + editedReview.getId() +
                    "' could not be found");
        }

        if (loggedInUser.getRole() != UserRole.ADMIN ||
                (loggedInUser.getRole() != UserRole.ADMIN &&
                        loggedInUser.getId() != review.get().getAuthor().getId())) {
            throw new IllegalStateException("Requester is neither the author nor an admin");
        }

        editedReview = reviewService.editReview(editedReview, movieId, loggedInUser.getId());

        return "redirect:/movie/details?movieId=" + editedReview.getMovie().getId() + "#reviews";
    }

    @PostMapping("/movie/review/delete")
    public String deleteReview(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long reviewId) {
        Optional<Review> review = reviewRepository.findById(reviewId);
        if (review.isEmpty()) {
            throw new EntityNotFoundException("Review with ID '" + reviewId + "' could not be found");
        }

        if (loggedInUser.getRole() != UserRole.ADMIN && loggedInUser.getId() != review.get().getAuthor().getId()) {
            throw new IllegalStateException("Requester is neither the author nor an admin");
        }

        Review deletedReview = reviewService.archiveReview(reviewId);
        return "redirect:/movie/details?movieId=" + deletedReview.getMovie().getId() + "#reviews";
    }

    // SHOWINGS

    @PostMapping("admin/movie/showing/new")
    public String newShowing(
            @AuthenticationPrincipal User loggedInUser,
            @ModelAttribute Showing newShowing,
            @RequestParam long movieId) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create showings");
        }

        Optional<Movie> movie = movieRepository.findById(movieId);
        if (movie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }

        Showing createdShowing = showingService.createShowing(newShowing, movieId);
        return "redirect:/movie/details?movieId=" + createdShowing.getMovie().getId() + "#showings";
    }

    @PostMapping("admin/movie/showing/delete")
    public String deleteShowing(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long showingId) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create showings");
        }

        Showing deletedShowing = showingService.archiveShowing(showingId);
        return "redirect:/movie/details?movieId=" + deletedShowing.getMovie().getId() + "#showings";
    }

    // MOVIES

    @PostMapping("admin/movie/new")
    public String newMovie(
            @AuthenticationPrincipal User loggedInUser,
            @ModelAttribute Movie movie,
            @RequestParam String castString) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create new movies");
        }

        movieService.createMovie(movie, castString);
        return "redirect:/admin/dashboard?view=movie";
    }

    @PostMapping("admin/movie/edit")
    public String editMovie(
            @AuthenticationPrincipal User loggedInUser,
            @ModelAttribute Movie editedMovie,
            @RequestParam long movieId,
            @RequestParam String castString) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can edit movies");
        }

        movieService.editMovie(editedMovie, movieId, castString);

        return "redirect:/movie/details?movieId=" + movieId;
    }

    @PostMapping("admin/movie/delete")
    public String deleteMovie(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long movieId) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can delete movies");
        }

        movieService.archiveMovie(movieId);
        return "redirect:/movies/browse";
    }

    // PROMOS

    @PostMapping("admin/movie/promo/new")
    public String newPromo(
            @AuthenticationPrincipal User loggedInuser,
            @ModelAttribute Promotion newPromo,
            @RequestParam long movieId) {
        if (loggedInuser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create promotions");
        }

        try {
            promotionService.createPromo(newPromo, movieId);
        } catch (MessagingException e) {
            // ignore... can't do anything at this point because retries didn't work
        }

        return "redirect:/movie/details?movieId=" + movieId + "#promos";
    }

    @PostMapping("admin/movie/promo/delete")
    public String deletePromo(
            @AuthenticationPrincipal User loggedInuser,
            @RequestParam long promoId,
            @RequestParam long movieId) {
        if (loggedInuser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can delete promotions");
        }

        promotionService.archivePromo(promoId);
        return "redirect:/movie/details?movieId=" + movieId + "#promos";
    }

    // AUDITORIUM
    @PostMapping("admin/auditoriums/new")
    public String newAuditorium(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam String newAuditoriumJson) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create new auditoriums");
        }

        Auditorium newAuditorium = null;
        try {
            newAuditorium = mapper.readValue(newAuditoriumJson, Auditorium.class);
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }

        auditoriumService.createAuditorium(newAuditorium);
        return "redirect:/admin/dashboard?view=auditoriums";
    }

    @PostMapping("admin/auditoriums/update")
    public String updateAuditorium(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long auditoriumId,
            @RequestParam(required = false) Boolean isUnavailable) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create new auditoriums");
        }

        if (isUnavailable == null) {
            isUnavailable = false;
        }

        auditoriumService.updateStatus(auditoriumId, !isUnavailable);
        return "redirect:/admin/dashboard?view=auditoriums";
    }

    @PostMapping("admin/auditoriums/delete")
    public String deleteAuditorium(
            @AuthenticationPrincipal User loggedInUser,
            @RequestParam long auditoriumId) {
        if (loggedInUser.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Only admins can create new auditoriums");
        }

        auditoriumService.archiveAuditorium(auditoriumId);
        return "redirect:/admin/dashboard?view=auditoriums";
    }

    /**
     * Initializes the Jackson JSON mapper.
     */
    private void initializeMapper() {
        if (!mapperInitialized) {
            mapper.registerModule(new JavaTimeModule());
            mapperInitialized = true;
        }
    }
}
