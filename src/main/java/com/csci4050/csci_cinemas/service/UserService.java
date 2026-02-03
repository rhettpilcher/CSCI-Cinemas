package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.configuration.AppConfig;
import com.csci4050.csci_cinemas.configuration.UserConfig;
import com.csci4050.csci_cinemas.model.data.embeddable.Address;
import com.csci4050.csci_cinemas.model.data.embeddable.UserRole;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.PwResetRequest;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.data.entity.User.UserBuilder;
import com.csci4050.csci_cinemas.model.data.entity.UserVerification;
import com.csci4050.csci_cinemas.repository.PwResetRequestRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.repository.UserVerificationRepository;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.search.engine.search.query.SearchResult;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.session.SearchSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

/**
 * Handles all user management tasks
 */
@Service
public class UserService implements UserDetailsService {
    private final Logger logger = LoggerFactory.getLogger(UserService.class);

    // Injections
    private final EmailService emailService;
    private final SpringTemplateEngine templateEngine;
    private final PwResetRequestRepository pwResetRequestRepository;
    private final UserRepository userRepository;
    private final UserConfig userConfig;
    private final AppConfig appConfig;
    private final UserVerificationRepository userVerificationRepository;
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;
    private final SessionRegistry sessionRegistry;

    /**
     * Injection-ready {@code UserService} constructor.
     */
    public UserService(EmailService emailService, SpringTemplateEngine templateEngine,
        PwResetRequestRepository pwResetRequestRepository, UserRepository userRepository,
        UserConfig userConfig, AppConfig appConfig, EntityManager entityManager,
        UserVerificationRepository userVerificationRepository, PasswordEncoder passwordEncoder,
        SessionRegistry sessionRegistry) {
        this.emailService = emailService;
        this.templateEngine = templateEngine;
        this.pwResetRequestRepository = pwResetRequestRepository;
        this.userRepository = userRepository;
        this.userConfig = userConfig;
        this.appConfig = appConfig;
        this.userVerificationRepository = userVerificationRepository;
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
        this.sessionRegistry = sessionRegistry;
    }

    /**
     * Searches all {@link User}s by name, email address, and phone number, with results ranked
     * by prioritization of the same order.
     *
     * @param query the phrase to search the user index for matches of
     * @param page the page of results to return
     * @param resultsPerPage the number of results to return per page
     *
     * @return at most {@code resultsPerPage}-many {@link User}s ranked by their match of the
     * provided {@code query}, prioritizing name, email address, then phone number
     */
    @Transactional
    public List<User> search(String query, int page, int resultsPerPage) {
        SearchSession searchSession = Search.session(entityManager);
        SearchResult<User> result = searchSession.search(User.class)
            .where(f ->
                f.match()
                    // Bias search results towards name, email, then phone number
                    .field( "name")
                    .boost(0.5f)
                    .field("emailAddress")
                    .boost(0.4f)
                    .field("phoneNumber")
                    .boost(0.1f)
                    .matching(query)
                    .fuzzy()
            )
            .fetch(page * resultsPerPage, resultsPerPage);
        return result.hits();
    }

    /**
     * Searches all {@link User}s by name, email address, and phone number, with results ranked
     * by prioritization of the same order.
     *
     * @param query the phrase to search the user index for matches of
     *
     * @return all {@link User}s ranked by their match of the
     * provided {@code query}, prioritizing name, email address, then phone number
     */
    @Transactional
    public List<User> search(String query) {
        SearchSession searchSession = Search.session(entityManager);
        SearchResult<User> result = searchSession.search(User.class)
            .where(f ->
                f.match()
                    // Bias search results towards name, email, then phone number
                    .field( "name")
                    .boost(0.5f)
                    .field("emailAddress")
                    .boost(0.4f)
                    .field("phoneNumber")
                    .boost(0.1f)
                    .matching(query)
                    .fuzzy()
            )
            .fetchAll();
        return result.hits();
    }

    /**
     * Edits the status of the {@link User} with ID {@code userId}.
     *
     * @param userId the ID of the {@code User} to edit the status of
     * @param isSuspended whether the {@code User} should be marked as suspended
     * @param isAdmin whether the {@code User} should be marked as a {@link UserRole#ADMIN}
     *
     * @throws EntityNotFoundException if a {@link User} could not be found with the provided ID
     */
    public void editUserStatus(long userId, Boolean isSuspended, Boolean isAdmin) throws
        EntityNotFoundException
    {
        // Validate user's existence
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        User updatedUser = user.get();
        updatedUser.updateStatus(isSuspended, isAdmin);
        userRepository.save(updatedUser);
    }

    /**
     * Archives the {@link User} with ID {@code userId}.
     *
     * @param userId the ID of the {@link User} to archive
     *
     * @return the {@link User} that was archived
     *
     * @throws EntityNotFoundException if a user with the provided ID couldn't be found
     * @throws IllegalStateException if the user is already archived
     */
    public User archiveUser(long userId) throws EntityNotFoundException, IllegalStateException {
        // Validate user's existence
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        if (user.get().isArchived()) {
            throw new IllegalStateException("User with ID '" + userId + "' is already archived");
        }

        user.get().setArchived(true);
        userRepository.save(user.get());
        return user.get();
    }

    /**
     * Updates the account info of the user with ID {@code userId}.
     *
     * @param userId the ID of the {@link User} whose info to update
     * @param updatedData the updated user data to use
     *
     * @throws EntityNotFoundException if a user could not be found for the provided {@code userId}
     * @throws ConstraintViolationException if the provided {@code updatedData} violates the
     * constraints of a {@link User}'s password
     * @throws IllegalStateException if the provided password is already in use by the user
     */
    public void editUser(
        long userId,
        User updatedData
    ) throws EntityNotFoundException, IllegalArgumentException, IllegalStateException {
        // Validate user's existence
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        User updatedUser = user.get();
        List<String> updatedFields = updatedUser.updateWith(updatedData);

        userRepository.saveAndFlush(updatedUser); // Flush since we're changing the principal
        try {
            sendProfileUpdatedEmail(userId, updatedFields);
        } catch (MessagingException e) {
            // ignore... can't do anything at this point because retries didn't work
        }

    }

    /**
     * Updates the password of the user with ID {@code userId} to the {@code newPassword}.
     *
     * @param userId the ID of the {@link User} whose info to update
     * @param newPassword the new password to associate with the user
     *
     * @throws EntityNotFoundException if a user could not be found for the provided {@code userId}
     * @throws ConstraintViolationException if the provided {@code newPassword} violates the
     * constraints of a {@link User}'s password
     * @throws IllegalStateException if the provided password is already in use by the user
     */
    public void updatePassword(long userId, String newPassword) {
        // Validate user's existence
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        User updatedUser = user.get();
        updatedUser.setPassword(passwordEncoder.encode(newPassword));

        userRepository.saveAndFlush(updatedUser); // Flush since we're changing the principal
    }

    /**
     * Registers a new user and saves their info to the database.
     *
     * @param name the full name of the user
     * @param password the password for the user's account
     * @param email the email address for the user
     * @param phoneNumber the user's phone number
     * @param homeAddress the user's home address, if they provided one
     * @param paymentMethod the payment method the user would like to use, if they provided one
     * @param enrolledInPromos whether the user has enrolled in promotions
     *
     * @throws ConstraintViolationException if the provided details violate the constraints of a
     * {@link User}'s fields
     * @throws IllegalStateException if a user with the provided {@code email} already exists
     *
     * @return the ID of the created {@link User} record
     */
    public long createUser(
        String name, String password, String email, String phoneNumber,
        Address homeAddress, PaymentMethod paymentMethod, boolean enrolledInPromos
    ) throws ConstraintViolationException, IllegalStateException, IllegalArgumentException {
        Optional<User> existingUser = userRepository.findByEmailAddress(email);
        if (existingUser.isPresent()) {
            throw new IllegalStateException("User with email address '" + email + "' already exists");
        }

        String hashedPw = passwordEncoder.encode(password);
        UserBuilder userBuilder = new UserBuilder(name, hashedPw, email, phoneNumber);
        if (homeAddress != null) {
            userBuilder.homeAddress(homeAddress);
        }
        if (paymentMethod != null) {
            userBuilder.addPaymentMethods(Set.of(paymentMethod));
        }

        userBuilder.enrolledInPromos(enrolledInPromos);

        User user = userBuilder.build();
        userRepository.saveAndFlush(user);
        return user.getId();
    }

    /**
     * Initiates verification for the user with ID {@code userId}.
     * @param userId the ID of the user to initiate verification for
     *
     * @throws MessagingException if the verification email fails to send
     * @throws EntityNotFoundException if a user with ID {@code userId} could not be found in the
     * database
     * @throws IllegalStateException if a verification request has already been sent and the cooldown
     * period hasn't ended yet
     */
    public void initiateVerification(long userId) throws MessagingException,
        EntityNotFoundException, IllegalStateException {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        List<UserVerification> pastVerifications = userVerificationRepository
            .findLatestForSubject(userId);

        if (!pastVerifications.isEmpty()) {
            Instant createdTimestamp = pastVerifications.getFirst().getCreated();
            Instant endOfCooldown = createdTimestamp
                .plus(userConfig.getMinVerificationCooldownMins(), ChronoUnit.MINUTES);
            if (!Instant.now().isAfter(endOfCooldown)) {
                throw new IllegalStateException(
                    "A verification request has already been sent in the last " +
                        userConfig.getMinVerificationCooldownMins() + " minutes");
            } else {
                // Mark the past one as completed
                UserVerification pastVerification = pastVerifications.getFirst();
                pastVerification.setCompleted(true);
                userVerificationRepository.save(pastVerification);
            }
        }

        UserVerification verificationRecord = new UserVerification(user.get());
        userVerificationRepository.saveAndFlush(verificationRecord);
        sendVerificationCodeEmail(verificationRecord.getId());
    }

    /**
     * Verifies the user with ID {@code userId} using the provided {@code verificationCode}.
     *
     * @param userId the ID of the {@link User} to verify
     * @param verificationCode the code sent to the user's email to verify them
     *
     * @throws EntityNotFoundException if a user with ID {@code userId} or user verification record
     * with code {@code verificationCode} could not be found
     * @throws IllegalArgumentException if the {@code verificationCode} does not match the User's
     * current code
     * @throws IllegalStateException if the user verification code has been used or has expired
     */
    public void verifyUser(long userId, String verificationCode) throws EntityNotFoundException,
        IllegalArgumentException, IllegalStateException
    {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId +
                "' could not be found not found");
        }

        Optional<UserVerification> userVerification = userVerificationRepository
            .findByCodeIsIgnoreCase(verificationCode);

        if (userVerification.isEmpty()) {
            throw new IllegalStateException("User verification request record with code '" +
                verificationCode + "' not found");
        }

        UserVerification verification = userVerification.get();
        if (verification.getSubject().getId() != userId) {
            throw new IllegalArgumentException("Verification code not for specified user");
        }

        if (verification.isCompleted()) {
            throw new IllegalStateException("User verification code has already been used");
        }

        Instant expirationTime = verification.getCreated()
            .plus(userConfig.getMaxVerificationCodeValidMins(), ChronoUnit.MINUTES);

        if (expirationTime.isBefore(Instant.now())) {
            throw new IllegalStateException("User verification code has expired");
        }

        if(!verification.getCode().equals(verificationCode)) {
            throw new IllegalArgumentException("Verification code is not correct");
        }

        // Record the completion of the verification procedure
        verification.setCompleted(true);
        userVerificationRepository.saveAndFlush(verification);
    }

    /**
     * Initiates a password reset operation for the user with the provided email address.
     *
     * @param email the email address of the user requesting the password reset
     *
     * @return the unique password reset token authorizing the reset procedure
     * @throws EntityNotFoundException if a user could not be found with the provided {@code email}
     * @throws IllegalStateException if a password reset request has already been initiated within
     * the cooldown period {@link UserConfig#getMinPwResetCooldownMins()}
     */
    public String initiatePasswordReset(String email) throws EntityNotFoundException,
        IllegalStateException
    {
        // Find the user first
        String normalizedEmail = User.removeSurroundingWhitespace(email);
        Optional<User> user = userRepository.findByEmailAddress(email);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with email address '" + normalizedEmail + "' could not be found");
        }

        // Check for recent password reset requests
        List<PwResetRequest> pastRequests = pwResetRequestRepository.findLatestForTarget(user.get().getId());
        UserConfig userConfig = this.userConfig;
        if (!pastRequests.isEmpty()) {
            Instant createdTimestamp = pastRequests.getFirst().getCreated();
            Instant endOfCooldown = createdTimestamp
                .plus(userConfig.getMinPwResetCooldownMins(), ChronoUnit.MINUTES);
            if (!Instant.now().isAfter(endOfCooldown)) {
                throw new IllegalStateException(
                    "A password reset request has already been sent in the last " +
                        userConfig.getMinPwResetCooldownMins() + " minutes");
            } else {
                // Mark the past one as completed
                PwResetRequest pastRequest = pastRequests.getFirst();
                pastRequest.setCompleted(true);
                pwResetRequestRepository.save(pastRequest);
            }
        }

        // If no password reset requests were made in the last five minutes, create the record
        PwResetRequest newRequest = new PwResetRequest(user.get());
        pwResetRequestRepository.save(newRequest);
        return newRequest.getResetToken();
    }

    /**
     * Resets the password of the user who initiated the request with token {@code resetToken} to
     * the {@code newPassword}.
     *
     * @param resetToken the unique token authorizing a password reset for the user
     * @param newPassword the new password to associate with the user
     *
     * @throws ConstraintViolationException if the password violates the constraints of a
     * {@link User}'s password
     * @throws EntityNotFoundException if a password reset request couldn't be found for the
     * provided {@code resetToken}
     * @throws IllegalStateException if the password reset request has expired
     */
    public void resetPassword(String resetToken, String newPassword) throws
        ConstraintViolationException, EntityNotFoundException, IllegalStateException
    {
        Optional<PwResetRequest> pwResetRequest = pwResetRequestRepository.findByResetToken(resetToken);

        // Ensure the token exists
        if (pwResetRequest.isEmpty()) {
            throw new EntityNotFoundException("Password reset request with token '" + resetToken +
                "' could not be found");
        }

        // Ensure the token hasn't been marked as completed already
        if (pwResetRequest.get().isCompleted()) {
            throw new IllegalStateException("The password reset token '" + resetToken +
                "' has already been used");
        }

        // Ensure the token is still valid
        Instant createdTimestamp = pwResetRequest.get().getCreated();
        Instant endOfValidity = createdTimestamp
            .plus(userConfig.getMaxPwResetLinkValidMins(), ChronoUnit.MINUTES);
        if (Instant.now().isAfter(endOfValidity)) {
            throw new IllegalStateException("The password reset token '" + resetToken +
                "' has expired");
        }

        // Update the password in the user record
        User updatedUser = pwResetRequest.get().getTarget();
        String hashedPw = passwordEncoder.encode(newPassword);
        updatedUser.setPassword(hashedPw);
        userRepository.save(updatedUser);

        // Mark the pwResetRequest as completed
        PwResetRequest updatedPwResetRequest = pwResetRequest.get();
        updatedPwResetRequest.setCompleted(true);
        pwResetRequestRepository.save(updatedPwResetRequest);
    }

    /**
     * Sends a password reset email to the provided user, if a user with the email exists and the
     * last email was sent greater than five minutes ago.
     *
     * @throws MessagingException if the email failed to send
     * @throws IllegalStateException if a password reset request hasn't been initiated with the
     * provided {@code resetToken}
     */
    public void sendPasswordResetEmail(String resetToken) throws MessagingException,
        IllegalStateException
    {
        Optional<PwResetRequest> pwResetRequest = pwResetRequestRepository
            .findByResetToken(resetToken);

        // Validate token
        if (pwResetRequest.isEmpty()) {
            logger.trace("Password reset email aborted: "
                + "A password reset request with token {} has not been initiated", resetToken);
            throw new IllegalStateException("A password reset request with token '" + resetToken +
                "' has not been initiated");
        }

        // Get the email addresses of the requester
        String[] recipient = {pwResetRequest.get().getTarget().getEmailAddress()};

        // Build the email context prior to populating the template
        Context ctx = new Context();
        ctx.setVariable("resetLink", appConfig.getBaseUrl() +
            "/account/reset-password/set-new?resetToken=" + resetToken);
        ctx.setVariable("minutesValid", userConfig.getMaxPwResetLinkValidMins());

        // Process the template and context
        String htmlBody = templateEngine.process("email/reset-password.html", ctx);

        // Send the email
        emailService.sendHtmlEmail(recipient, "Reset Your Password", htmlBody);
    }

    /**
     * Sends a profile updated email to the provided user.
     *
     * @param userId the ID of the user whose profile was changed and to send the email to
     * @param updatedFields the fields that were updated
     *
     * @throws MessagingException if the email failed to send
     * @throws EntityNotFoundException if a {@code User} could not be found for the provided
     * {@code userId}
     */
    public void sendProfileUpdatedEmail(long userId, List<String> updatedFields)
        throws MessagingException,
        EntityNotFoundException
    {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            logger.trace("Profile update email aborted: " +
                "A user with ID {} does not exist", userId);
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }

        // Get the email addresses of the requester
        String[] recipient = {user.get().getEmailAddress()};

        Context ctx = new Context();
        ctx.setVariable("name", user.get().getName());
        ctx.setVariable("updatedFields", updatedFields);
        String htmlBody = templateEngine.process("email/profile-updated.html", ctx);

        // Send the email
        emailService.sendHtmlEmail(recipient, "Your Profile was Updated", htmlBody);
    }

    /**
     * Sends a verification code email for the provided user verification request.
     *
     * @param userVerificationId the ID of the {@link UserVerification} request to send an email for
     *
     * @throws MessagingException if the email failed to send
     * @throws EntityNotFoundException if a {@code UserVerification} record could not be found for
     * the provided {@code userVerificationId}
     */
    public void sendVerificationCodeEmail(long userVerificationId) throws MessagingException {
        Optional<UserVerification> userVerification = userVerificationRepository.findById(userVerificationId);
        if (userVerification.isEmpty()) {
            logger.trace("Verification code email aborted: " +
                "A user verification record with ID {} does not exist", userVerificationId);
            throw new EntityNotFoundException("User verification record with ID '" +
                userVerificationId + "' could not be found");
        }

        // Get the email address of the requester
        String[] recipient = {userVerification.get().getSubject().getEmailAddress()};

        Context ctx = new Context();
        ctx.setVariable("code", userVerification.get().getCode());
        String htmlBody = templateEngine.process("email/verification-code.html", ctx);

        // Send the email
        emailService.sendHtmlEmail(recipient, "Your Verification Code", htmlBody);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> user = userRepository.findByEmailAddress(username);
        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User '" + username + "' could not be found");
        }

        return user.get();
    }

    /**
     * Logs out all sessions for the provided user globally.
     * @param user the user to log out of all active sessions
     */
    public void logoutGlobally(User user) {
        List<SessionInformation> userSessions = sessionRegistry.getAllSessions(user, false);
        for (SessionInformation session : userSessions) {
            session.expireNow();
        }
    }
}
