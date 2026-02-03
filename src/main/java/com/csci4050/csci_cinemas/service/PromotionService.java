package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.PromotionRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

/**
 * Responsible for promotion campaign management
 */
@Service
public class PromotionService {
    private final Logger logger = LoggerFactory.getLogger(PromotionService.class);

    // Injections
    private final EmailService emailService;
    private final SpringTemplateEngine templateEngine;
    private final PromotionRepository promotionRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final StatsService statsService;

    /**
     * Injection-ready {@code PromotionService} constructor.
     */
    public PromotionService(EmailService emailService, SpringTemplateEngine templateEngine,
        PromotionRepository promotionRepository, UserRepository userRepository,
        MovieRepository movieRepository, StatsService statsService
    ) {
        this.emailService = emailService;
        this.templateEngine = templateEngine;
        this.promotionRepository = promotionRepository;
        this.userRepository = userRepository;
        this.movieRepository = movieRepository;
        this.statsService = statsService;
    }

    /**
     * Gets all unarchived promos for the movie and bundles them with their stats.
     * @param movieId the ID of the movie to retrieve promos for
     *
     * @return the promos for the desired movie bundled alongside their stats
     */
    public List<Promotion> getAllForMovieWithStats(long movieId) {
        List<Promotion> promotions = promotionRepository.findAllUnarchivedFor(movieId);
        for (Promotion promotion : promotions) {
            promotion.setStats(statsService.getPromoStats(promotion.getId()));
        }

        return promotions;
    }

    /**
     * Determines whether the provided {@code promoCode} is valid based on archive status, current
     * time compared to promo period, and existence of specified promo code.
     *
     * @param promoCode the promo code whose validity to check
     * @param movieId the ID of the movie the promo code is trying to be applied to
     *
     * @return {@code true} if the promo code exists, is active, and is valid for the provided
     * {@code movieId}, else {@code false}
     */
    public boolean isValidPromoCode(String promoCode, long movieId) {
        Optional<Promotion> inputtedPromo = promotionRepository.findByPromoCode(promoCode);

        // Does the promo code exist and is unarchived?
        if (inputtedPromo.isPresent() && !inputtedPromo.get().isArchived()) {
            // Is it for the movie?
            if (inputtedPromo.get().getMovie().getId() == movieId) {
                // Is it still valid?
                return inputtedPromo.get().getDateRange().includes(LocalDate.now());
            }
        }

        return false;
    }

    /**
     * Creates a new promotion for the desired movie.
     *
     * @param newPromo the new promotion to create
     * @param movieId the ID of the {@link Movie} the promotion applies to
     *
     * @throws EntityNotFoundException if no {@link Movie} exists for the provided {@code movieId}
     * @throws ConstraintViolationException if the provided {@link Promotion}'s details are invalid
     *
     * @return the newly-created promotion
     */
    public Promotion createPromo(Promotion newPromo, long movieId) throws EntityNotFoundException,
        ConstraintViolationException, MessagingException {
        Optional<Movie> movie = movieRepository.findById(movieId);
        if (movie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }
        newPromo.setMovie(movie.get());

        promotionRepository.save(newPromo);
        announceNewPromo(newPromo.getId());
        return newPromo;
    }

    /**
     * Archives the promotion with ID {@code promotionId}.
     *
     * @param promotionId the ID of the {@link Promotion} to archive
     * @throws EntityNotFoundException if a {@link Promotion} could not be found with the provided
     * {@code promotionId}
     */
    public void archivePromo(long promotionId) throws EntityNotFoundException {
        Optional<Promotion> promotion = promotionRepository.findById(promotionId);
        if (promotion.isEmpty()) {
            throw new EntityNotFoundException("Promotion with ID '" + promotionId + "' could not be found");
        }

        Promotion updatedPromo = promotion.get();
        updatedPromo.setArchived(true);
        promotionRepository.save(updatedPromo);
    }

    /**
     * Announce the promotion with ID {@code promoId} as new to all users who are subscribed to
     * promotional emails.
     *
     * @param promoId the ID of the promotion whose information to send out
     *
     * @throws MessagingException if the email failed to send
     */
    public void announceNewPromo(long promoId) throws MessagingException {
        // Get promo details
        Optional<Promotion> promo = promotionRepository.findById(promoId);

        if (promo.isEmpty()) {
            logger.trace("Promo announcement aborted: No promotion found for promoId {}", promoId);
            return;
        }

        // Get the email addresses of all Users who are subscribed to promos
        String[] recipients = userRepository.findAllPromoSubscriberEmails().toArray(new String[0]);

        // Build the email context prior to populating the template
        Context ctx = new Context();
        ctx.setVariable("text", promo.get().getDescription());

        // Process the template and context
        String htmlBody = templateEngine.process("email/new-promotion.html", ctx);

        // Send the email
        emailService.sendHtmlEmail(recipients, promo.get().getName(), htmlBody);
    }
}
