package com.csci4050.csci_cinemas.component.security;

import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.data.entity.UserVerification;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.repository.UserVerificationRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * User verification gate. Requires users to verify their email address before accessing
 * AuthN-blocked content.
 */
@Component
public class VerificationGate extends OncePerRequestFilter {
    // Injected dependencies
    private final UserVerificationRepository userVerificationRepository;
    private final UserRepository userRepository;

    /**
     * Injection-ready {@code VerificationGate} constructor
     */
    public VerificationGate(UserVerificationRepository userVerificationRepository,
        UserRepository userRepository) {
        this.userVerificationRepository = userVerificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException {

        // Don't bother blocking requests to the verify page
        if (request.getRequestURI().contains("/account/verify") ||
            request.getRequestURI().contains("/api/account/check-verification-code") ||
            request.getRequestURI().contains("/api/account/logout") ||
            request.getRequestURI().contains("/css") || request.getRequestURI().contains("/images")
        ) {
            filterChain.doFilter(request, response);
            return;
        }

        // Check if user is logged in and verified
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated() &&
            !("AnonymousUser".equals(authentication.getPrincipal()))
        ) {
            String email = authentication.getName();
            Optional<User> userRecord = userRepository.findByEmailAddress(email);

            // User is guaranteed to exist, since they are logged in
            // Get their latest verification status
            List<UserVerification> verifications = userVerificationRepository.findLatestForSubject(
                userRecord.get().getId());

            boolean requestIsVerificationSource =
                request.getRequestURI().contains("/api/account/resend-verification-code") ||
                    request.getRequestURI().contains("/api/account/check-verification-code") ||
                    request.getRequestURI().contains("/account/verify");
            if ((verifications.isEmpty() || !verifications.getFirst().isCompleted()) && !requestIsVerificationSource) {
                response.sendRedirect("/account/verify");
                return;
            }
        }

        // If we make it here, we're authenticated and verified, so continue
        filterChain.doFilter(request, response);
    }
}
