package com.csci4050.csci_cinemas.component.dbinit;

import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import com.csci4050.csci_cinemas.repository.BookingRepository;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.PromotionRepository;
import com.csci4050.csci_cinemas.repository.ReviewRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import com.csci4050.csci_cinemas.repository.TicketRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Exposes database-wide management operations, such as clears.
 */
@Service
public class DatabaseManager {
    private final AuditoriumRepository auditoriumRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PromotionRepository promotionRepository;
    private final ReviewRepository reviewRepository;
    private final ShowingRepository showingRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    /**
     * Injection-ready DBM Service constructor.
     */
    public DatabaseManager(AuditoriumRepository auditoriumRepository,
        BookingRepository bookingRepository, MovieRepository movieRepository,
        PaymentMethodRepository paymentMethodRepository, PromotionRepository promotionRepository,
        ReviewRepository reviewRepository, ShowingRepository showingRepository,
        TicketRepository ticketRepository, UserRepository userRepository) {
        this.auditoriumRepository = auditoriumRepository;
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.promotionRepository = promotionRepository;
        this.reviewRepository = reviewRepository;
        this.showingRepository = showingRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    /**
     * Deletes all entities from the database.
     */
    public void deleteAllEntities() {
        // In reverse-dependency order
        ticketRepository.deleteAll();
        bookingRepository.deleteAll();
        promotionRepository.deleteAll();
        paymentMethodRepository.deleteAll();
        showingRepository.deleteAll();
        reviewRepository.deleteAll();
        auditoriumRepository.deleteAll();
        movieRepository.deleteAll();
        userRepository.deleteAll();
    }
}
