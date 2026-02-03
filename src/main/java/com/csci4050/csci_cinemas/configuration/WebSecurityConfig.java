package com.csci4050.csci_cinemas.configuration;

import com.csci4050.csci_cinemas.component.security.RedirectAuthenticationFailureHandler;
import com.csci4050.csci_cinemas.component.security.VerificationGate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Web security configuration beans
 */
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {
    // Injected dependencies
    private final VerificationGate verificationGate;
    private final RedirectAuthenticationFailureHandler redirectAuthenticationFailureHandler;
    private final AppConfig appConfig;

    /**
     * Injection-ready {@code WebSecurityConfig} constructor
     */
    public WebSecurityConfig(VerificationGate verificationGate,
        RedirectAuthenticationFailureHandler redirectAuthenticationFailureHandler,
        AppConfig appConfig
    ) {
        this.verificationGate = verificationGate;
        this.redirectAuthenticationFailureHandler = redirectAuthenticationFailureHandler;
        this.appConfig = appConfig;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .sessionManagement(session -> session
                .maximumSessions(1)
            )
            .addFilterAfter(verificationGate, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(
                    "/api/admin/**",
                    "/admin/**"
                ).hasAuthority("ROLE_ADMIN")
                .requestMatchers(
                    "/account/profile",
                    "/api/account/edit",
                    "/api/account/payment-method/**",
                    "/booking/**",
                    "/api/booking/new",
                    "/api/movie/review/**",
                    "/api/account/update-password",
                    "/api/account/check-verification-code",
                    "/api/account/resend-verification-code"
                ).authenticated()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginPage("/account/login")
                .loginProcessingUrl("/api/account/login")
                .usernameParameter("email")
                .failureHandler(redirectAuthenticationFailureHandler)
                .permitAll()
            )
            .rememberMe(rememberMe -> rememberMe.key(appConfig.getRememberMeKey()))
            .logout(logout -> logout
                .logoutSuccessUrl("/")
                .logoutUrl("/api/account/logout")
                .deleteCookies("JSESSIONID")
            )
            .sessionManagement(session -> session
                .maximumSessions(3)
                .expiredUrl("/account/login")
            );
        ;

        return http.build();
    }

    @Bean
    public static RoleHierarchy roleHierarchy() {
        return RoleHierarchyImpl.withDefaultRolePrefix()
            .role("ADMIN").implies("DEFAULT")
            .build();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }
}
