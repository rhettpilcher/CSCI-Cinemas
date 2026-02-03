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

/**
 * A provider of data for all database entity types
 */
public interface DataProvider {

    /**
     * Gets a list of valid {@link Actor} entities.
     *
     * @return a {@link List} of valid {@link Actor}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Actor> getActors() throws Exception;

    /**
     * Gets a list of valid {@link User} entities.
     *
     * @return a {@link List} of valid {@link User}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<User> getUsers() throws Exception;

    /**
     * Gets a list of valid {@link PwResetRequest} entities.
     *
     * @return a {@link List} of valid {@link PwResetRequest}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<PwResetRequest> getPwResetRequests() throws Exception;

    /**
     * Gets a list of valid {@link UserVerification} entities.
     *
     * @return a {@link List} of valid {@link UserVerification}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<UserVerification> getUserVerifications() throws Exception;

    /**
     * Gets a list of valid {@link Movie} entities.
     *
     * @return a {@link List} of valid {@link Movie}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Movie> getMovies() throws Exception;

    /**
     * Gets a list of valid {@link Auditorium} entities.
     *
     * @return a {@link List} of valid {@link Auditorium}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Auditorium> getAuditoriums() throws Exception;

    /**
     * Gets a list of valid {@link Review} entities.
     *
     * @return a {@link List} of valid {@link Review}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Review> getReviews() throws Exception;

    /**
     * Gets a list of valid {@link Showing} entities.
     *
     * @return a {@link List} of valid {@link Showing}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Showing> getShowings() throws Exception;

    /**
     * Gets a list of valid {@link PaymentMethod} entities.
     *
     * @return a {@link List} of valid {@link PaymentMethod}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<PaymentMethod> getPaymentMethods() throws Exception;

    /**
     * Gets a list of valid {@link Promotion} entities.
     *
     * @return a {@link List} of valid {@link Promotion}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Promotion> getPromotions() throws Exception;

    /**
     * Gets a list of valid {@link Booking} entities.
     *
     * @return a {@link List} of valid {@link Booking}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Booking> getBookings() throws Exception;

    /**
     * Gets a list of valid {@link Ticket} entities.
     *
     * @return a {@link List} of valid {@link Ticket}s
     * @throws Exception if a problem occurs while getting the data
     */
    List<Ticket> getTickets() throws Exception;

    /**
     * Runs some optionally-defined, post-data persist procedure.
     */
    default void runPostPersistProcedure() {};

    /**
     * Runs some optionally-defined, pre-data persist procedure.
     */
    default void runPrePersistProcedure() {};
}
