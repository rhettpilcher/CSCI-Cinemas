package com.csci4050.csci_cinemas.component.dbinit;

import com.csci4050.csci_cinemas.repository.ActorRepository;
import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import com.csci4050.csci_cinemas.repository.BookingRepository;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.PromotionRepository;
import com.csci4050.csci_cinemas.repository.PwResetRequestRepository;
import com.csci4050.csci_cinemas.repository.ReviewRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import com.csci4050.csci_cinemas.repository.TicketRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.repository.UserVerificationRepository;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Database initializer that runs if and only if the {@code --data} flag is included at startup
 */
@Component
@Order(1)
public class DatabaseInitializer implements CommandLineRunner {
    private final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final DatabaseManager databaseManager;
    private final PredefinedDataLoader predefinedDataLoader;
    private final MockDataGenerator mockDataGenerator;

    private final ActorRepository actorRepository;
    private final AuditoriumRepository auditoriumRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PromotionRepository promotionRepository;
    private final PwResetRequestRepository pwResetRequestRepository;
    private final ReviewRepository reviewRepository;
    private final ShowingRepository showingRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final UserVerificationRepository userVerificationRepository;

    /**
     * Injection-ready {@code DatabaseInitializer} constructor.
     */
    public DatabaseInitializer(DatabaseManager databaseManager,
        PredefinedDataLoader predefinedDataLoader, MockDataGenerator mockDataGenerator,
        ActorRepository actorRepository, AuditoriumRepository auditoriumRepository,
        BookingRepository bookingRepository, MovieRepository movieRepository,
        PaymentMethodRepository paymentMethodRepository, PromotionRepository promotionRepository,
        PwResetRequestRepository pwResetRequestRepository, ReviewRepository reviewRepository,
        ShowingRepository showingRepository, TicketRepository ticketRepository,
        UserRepository userRepository, UserVerificationRepository userVerificationRepository,
        EntityManager entityManager
    ) {
        this.databaseManager = databaseManager;
        this.predefinedDataLoader = predefinedDataLoader;
        this.mockDataGenerator = mockDataGenerator;

        this.actorRepository = actorRepository;
        this.auditoriumRepository = auditoriumRepository;
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.promotionRepository = promotionRepository;
        this.pwResetRequestRepository = pwResetRequestRepository;
        this.reviewRepository = reviewRepository;
        this.showingRepository = showingRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.userVerificationRepository = userVerificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Initialize with what data?
        if (args.length >= 1 && args[0].startsWith("--data")) {
            logger.debug("Running database initializer...");
            // Pull from a specific dataset
            if (args[0].contains("=")) {
                String datasetName = args[0].split("=")[1];
                DataProvider dataProvider;

                // Determine the dataset to initialize the database from
                if (datasetName.startsWith("predefined")) {
                    String predefinedName = datasetName.split("-")[1];

                    logger.info("Populating the database with data from predefined set \"{}\"",
                        predefinedName);
                    predefinedDataLoader.configure("data/mock/" + predefinedName +
                        "/" + predefinedName + "-");

                    dataProvider = predefinedDataLoader;

                } else if (datasetName.equals("random")) {
                    logger.info("Populating the dataset with random mock data");

                    dataProvider = mockDataGenerator;

                } else if (datasetName.equals("none")) {
                    logger.info("Clearing the database");
                    databaseManager.deleteAllEntities();
                    logger.info("Database cleared");
                    return;
                } else {
                    throw new RuntimeException("Unknown dataset name: " + datasetName);
                }

                databaseManager.deleteAllEntities();

                // Attempt to generate, then save the generated data
                try {
                    dataProvider.runPrePersistProcedure();
                    actorRepository.saveAllAndFlush(dataProvider.getActors());
                    userRepository.saveAllAndFlush(dataProvider.getUsers());
                    pwResetRequestRepository.saveAllAndFlush(dataProvider.getPwResetRequests());
                    userVerificationRepository.saveAllAndFlush(dataProvider.getUserVerifications());
                    movieRepository.saveAllAndFlush(dataProvider.getMovies());
                    auditoriumRepository.saveAllAndFlush(dataProvider.getAuditoriums());
                    reviewRepository.saveAllAndFlush(dataProvider.getReviews());
                    showingRepository.saveAllAndFlush(dataProvider.getShowings());
                    paymentMethodRepository.saveAllAndFlush(dataProvider.getPaymentMethods());
                    promotionRepository.saveAllAndFlush(dataProvider.getPromotions());
                    bookingRepository.saveAllAndFlush(dataProvider.getBookings());
                    ticketRepository.saveAllAndFlush(dataProvider.getTickets());
                    dataProvider.runPostPersistProcedure();

                    logger.info("Completed database population");
                } catch (Exception e) {
                    logger.error(e.getMessage());
                    throw new RuntimeException(e);
                }
            }
        } else {
            logger.info("Starting with existing database configuration");
        }
    }
}
