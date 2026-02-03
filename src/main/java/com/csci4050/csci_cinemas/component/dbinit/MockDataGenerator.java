package com.csci4050.csci_cinemas.component.dbinit;

import com.csci4050.csci_cinemas.model.data.entity.Actor;
import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.PaymentMethod;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.model.data.entity.PwResetRequest;
import com.csci4050.csci_cinemas.model.data.entity.Review;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.data.entity.Ticket;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.data.entity.UserVerification;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

// TODO: Implement
/**
 * Generates random, configurable mock data from various APIs
 */
@Component
public class MockDataGenerator implements DataProvider {
    private final Logger logger = LoggerFactory.getLogger(MockDataGenerator.class);

    /**
     * Injection-ready {@code MockDataGenerator} constructor.
     */
    public MockDataGenerator() {}

    @Override
    public List<Actor> getActors() throws Exception {
        return List.of();
    }

    @Override
    public List<User> getUsers() throws Exception {
        return List.of();
    }

    @Override
    public List<Movie> getMovies() throws Exception {
        return List.of();
    }

    @Override
    public List<Auditorium> getAuditoriums() throws Exception {
        return List.of();
    }

    @Override
    public List<Review> getReviews() throws Exception {
        return List.of();
    }

    @Override
    public List<Showing> getShowings() throws Exception {
        return List.of();
    }

    @Override
    public List<PaymentMethod> getPaymentMethods() throws Exception {
        return List.of();
    }

    @Override
    public List<Promotion> getPromotions() throws Exception {
        return List.of();
    }

    @Override
    public List<PwResetRequest> getPwResetRequests() throws Exception {
        return List.of();
    }

    @Override
    public List<UserVerification> getUserVerifications() throws Exception {
        return List.of();
    }

    @Override
    public List<Booking> getBookings() throws Exception {
        return List.of();
    }

    @Override
    public List<Ticket> getTickets() throws Exception {
        return List.of();
    }
}
