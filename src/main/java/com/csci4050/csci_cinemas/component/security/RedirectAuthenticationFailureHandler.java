package com.csci4050.csci_cinemas.component.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

/**
 * Handles authentication failures by redirecting to the login page with the error flag/arg set.
 */
@Component
public class RedirectAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
        AuthenticationException exception) throws IOException, ServletException {

        if (exception instanceof DisabledException) {
            response.sendRedirect("/account/login?disabled=true");
            return;
        }

        response.sendRedirect("/account/login?retry=true");
    }
}
