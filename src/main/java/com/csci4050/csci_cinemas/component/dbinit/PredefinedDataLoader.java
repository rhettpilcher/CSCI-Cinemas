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
import com.csci4050.csci_cinemas.repository.ActorRepository;
import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import com.csci4050.csci_cinemas.repository.BookingRepository;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.PaymentMethodRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Loads predefined JSON file data into the database
 */
@Component
public class PredefinedDataLoader implements DataProvider {
    private final Logger logger = LoggerFactory.getLogger(PredefinedDataLoader.class);

    private static final ObjectMapper mapper = new ObjectMapper();
    private static boolean mapperInitialized = false;

    private String sourceFilepathPrefix;

    // Time-shifting constants
    // The original reference point for predefined temporal attributes
    private static final LocalDateTime originalReferencePoint =
        LocalDateTime.of(2026, 1, 1, 12, 0);
    // The reference point to shift temporal attributes around before persisting the entity
    private static final LocalDateTime newReferencePoint = LocalDateTime.now();

    // Injected dependencies
    private final ActorRepository actorRepository;
    private final AuditoriumRepository auditoriumRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final ShowingRepository showingRepository;
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    /**
     * Injection-ready {@code PredefinedDataLoader} constructor.
     */
    public PredefinedDataLoader(ActorRepository actorRepository,
        AuditoriumRepository auditoriumRepository, BookingRepository bookingRepository,
        MovieRepository movieRepository, PaymentMethodRepository paymentMethodRepository,
        ShowingRepository showingRepository, UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {

        this.actorRepository = actorRepository;
        this.auditoriumRepository = auditoriumRepository;
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.showingRepository = showingRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

        initializeMapper();
    }

    /**
     * Configures the loader to look for JSON files with the provided {@code sourceFilepathPrefix}.
     *
     * @param sourceFilepathPrefix the prefix to all JSON files in the desired dataset
     */
    public void configure(String sourceFilepathPrefix) {
        this.sourceFilepathPrefix = sourceFilepathPrefix;
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     */
    @Override
    public List<Actor> getActors() throws IOException {
        logger.debug("Loading actors from file \"{}actors.json\"", sourceFilepathPrefix);
        Actor[] actors = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "actors.json").getInputStream(),
            Actor[].class
        );
        return List.of(actors);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     */
    @Override
    public List<User> getUsers() throws IOException {
        logger.debug("Loading users from file \"{}users.json\"", sourceFilepathPrefix);
        User[] users = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "users.json").getInputStream(),
            User[].class
        );

        // Hash the passwords
        for (User user : users) {
            String hashedPw = passwordEncoder.encode(user.getPassword());
            user.setPassword(hashedPw);
        }

        return List.of(users);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    public List<PwResetRequest> getPwResetRequests()
        throws IOException, IllegalStateException {

        // Deserialize the promotion first
        logger.debug("Loading password reset requests from file \"{}pwResetRequests.json\"", sourceFilepathPrefix);
        PwResetRequest[] pwResetRequests = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "pwResetRequests.json").getInputStream(),
            PwResetRequest[].class
        );

        // Place the correct, related entities in each request's attributes and shift temporals
        int i = 1;
        for (PwResetRequest pwResetRequest : pwResetRequests) {
            Optional<User> target = userRepository.findById(pwResetRequest.getTarget().getId());
            if (target.isPresent()) {
                pwResetRequest.setTarget(target.get());
            } else {
                throw new IllegalStateException("PwResetRequest#" + i +
                    " references User#" + pwResetRequest.getTarget().getId() +
                    ", which does not exist");
            }

            pwResetRequest.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(pwResetRequests);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    public List<UserVerification> getUserVerifications()
        throws IOException, IllegalStateException {

        // Deserialize the promotion first
        logger.debug("Loading user verification records from file \"{}userVerifications.json\"",
            sourceFilepathPrefix);
        UserVerification[] userVerifications = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "userVerifications.json").getInputStream(),
            UserVerification[].class
        );

        // Place the correct, related entities in each request's attributes and shift temporals
        int i = 1;
        for (UserVerification userVerification : userVerifications) {
            Optional<User> subject = userRepository.findById(userVerification.getSubject().getId());
            if (subject.isPresent()) {
                userVerification.setSubject(subject.get());
            } else {
                throw new IllegalStateException("UserVerification#" + i +
                    " references User#" + userVerification.getSubject().getId() +
                    ", which does not exist");
            }

            userVerification.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(userVerifications);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     */
    @Override
    public List<Movie> getMovies() throws IOException {
        logger.debug("Loading movies from file \"{}movies.json\"", sourceFilepathPrefix);
        Movie[] movies = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "movies.json").getInputStream(),
            Movie[].class
        );

        // Place the correct, related entities in the movie
        int i = 1;
        for (Movie movie : movies) {
            List<Actor> actorEntities = new ArrayList<>();
            for (Actor actor : movie.getCast()) {
                Optional<Actor> actorEntity = actorRepository.findById(actor.getId());
                if (actorEntity.isPresent()) {
                    actorEntities.add(actorEntity.get());
                    List<Movie> moviesForActor = actorEntity.get().getMovies();
                    if (moviesForActor == null) {
                        moviesForActor = new ArrayList<>();
                    }

                    // Also add the movie to the associated actor
                    moviesForActor.add(movie);
                    actorRepository.save(actorEntity.get());
                } else {
                    throw new IllegalStateException("Movie#" + i +
                        " references Actor#" + actor.getId() +
                        ", which does not exist");
                }
            }
            movie.setCast(actorEntities);
        }

        return List.of(movies);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     */
    @Override
    public List<Auditorium> getAuditoriums() throws IOException {
        logger.debug("Loading auditoriums from file \"{}auditoriums.json\"", sourceFilepathPrefix);
        Auditorium[] auditoriums = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "auditoriums.json").getInputStream(),
            Auditorium[].class
        );
        return List.of(auditoriums);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    @Override
    public List<Review> getReviews()
        throws IOException, IllegalStateException {

        // Deserialize the reviews first
        logger.debug("Loading reviews from file \"{}reviews.json\"", sourceFilepathPrefix);
        Review[] reviews = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "reviews.json").getInputStream(),
            Review[].class
        );

        // Place the correct, related entities in each review's attributes and shift temporals
        int i = 1;
        for (Review review : reviews) {
            Optional<Movie> movie = movieRepository.findById(review.getMovie().getId());
            if (movie.isPresent()) {
                review.setMovie(movie.get());
            } else {
                throw new IllegalStateException("Review#" + i +
                    " references Movie#" + review.getMovie().getId() +
                    ", which does not exist");
            }

            Optional<User> author = userRepository.findById(review.getAuthor().getId());
            if (author.isPresent()) {
                review.setAuthor(author.get());
            } else {
                throw new IllegalStateException("Review#" + i +
                    " references User#" + review.getAuthor().getId() +
                    ", which does not exist");
            }

            review.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(reviews);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    @Override
    public List<Showing> getShowings()
        throws IOException, IllegalStateException {

        // Deserialize the showings first
        logger.debug("Loading showings from file \"{}showings.json\"", sourceFilepathPrefix);
        Showing[] showings = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "showings.json").getInputStream(),
            Showing[].class
        );

        // Place the correct, related entities in each showing's attributes and shift temporals
        int i = 1;
        for (Showing showing : showings) {
            Optional<Auditorium> auditorium = auditoriumRepository.findById(showing.getAuditorium().getId());
            if (auditorium.isPresent()) {
                showing.setAuditorium(auditorium.get());
            } else {
                throw new IllegalStateException("Showing#" + i +
                    " references Auditorium#" + showing.getAuditorium().getId() +
                    ", which does not exist");
            }

            Optional<Movie> movie = movieRepository.findById(showing.getMovie().getId());
            if (movie.isPresent()) {
                showing.setMovie(movie.get());
            } else {
                throw new IllegalStateException("Showing#" + i +
                    " references Movie#" + showing.getMovie().getId() + ", which does not exist");
            }

            showing.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(showings);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    @Override
    public List<PaymentMethod> getPaymentMethods()
        throws IOException, IllegalStateException {

        // Deserialize the payment methods first
        logger.debug("Loading payment methods from file \"{}paymentMethods.json\"", sourceFilepathPrefix);
        PaymentMethod[] paymentMethods = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "paymentMethods.json").getInputStream(),
            PaymentMethod[].class
        );

        // Place the correct, related entities in each payment method's attributes and shift
        // temporals
        int i = 1;
        for (PaymentMethod paymentMethod : paymentMethods) {
            Optional<User> cardholder = userRepository
                .findById(paymentMethod.getCardholder().getId());
            if (cardholder.isPresent()) {
                paymentMethod.setCardholder(cardholder.get());
            } else {
                throw new IllegalStateException("PaymentMethod#" + i +
                    " references User#" + paymentMethod.getCardholder().getId() +
                    ", which does not exist");
            }

            paymentMethod.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(paymentMethods);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    @Override
    public List<Promotion> getPromotions()
        throws IOException, IllegalStateException {

        // Deserialize the promotion first
        logger.debug("Loading promotions from file \"{}promotions.json\"", sourceFilepathPrefix);
        Promotion[] promotions = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "promotions.json").getInputStream(),
            Promotion[].class
        );

        // Place the correct, related entities in each promotion's attributes and shift temporals
        int i = 1;
        for (Promotion promotion : promotions) {
            Optional<Movie> movie = movieRepository.findById(promotion.getMovie().getId());
            if (movie.isPresent()) {
                promotion.setMovie(movie.get());
            } else {
                throw new IllegalStateException("Promotion#" + i +
                    " references Movie#" + promotion.getMovie().getId() +
                    ", which does not exist");
            }

            promotion.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(promotions);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    @Override
    public List<Booking> getBookings()
        throws IOException, IllegalStateException {

        // Deserialize the booking first
        logger.debug("Loading bookings from file \"{}bookings.json\"", sourceFilepathPrefix);
        Booking[] bookings = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "bookings.json").getInputStream(),
            Booking[].class
        );

        // Place the correct, related entities in each promotion's attributes and shift temporals
        int i = 1;
        for (Booking booking : bookings) {
            Optional<Showing> showing = showingRepository.findById(booking.getShowing().getId());
            if (showing.isPresent()) {
                booking.setShowing(showing.get());
            } else {
                throw new IllegalStateException("Booking#" + i +
                    " references Showing#" + booking.getShowing().getId() +
                    ", which does not exist");
            }

            Optional<PaymentMethod> paymentMethod = paymentMethodRepository
                .findById(booking.getPaymentMethod().getId());
            if (paymentMethod.isPresent()) {
                booking.setPaymentMethod(paymentMethod.get());
            } else {
                throw new IllegalStateException("Booking#" + i +
                    " references PaymentMethod#" + booking.getPaymentMethod().getId() +
                    ", which does not exist");
            }

            Optional<User> purchaser = userRepository.findById(booking.getPurchaser().getId());
            if (purchaser.isPresent()) {
                booking.setPurchaser(purchaser.get());
            } else {
                throw new IllegalStateException("Booking#" + i +
                    " references User#" + booking.getPurchaser().getId() +
                    ", which does not exist");
            }

            booking.shift(originalReferencePoint, newReferencePoint);

            i++;
        }

        return List.of(bookings);
    }

    /**
     * {@inheritDoc}
     * @throws IOException if the file cannot be read
     * @throws IllegalStateException if an entity read from the JSON references another entity that
     * does not exist
     */
    @Override
    public List<Ticket> getTickets()
        throws IOException, IllegalStateException {

        // Deserialize the tickets first
        logger.debug("Loading tickets from file \"{}tickets.json\"", sourceFilepathPrefix);
        Ticket[] tickets = mapper.readValue(
            new ClassPathResource(sourceFilepathPrefix + "tickets.json").getInputStream(),
            Ticket[].class
        );

        // Place the correct, related entities in each ticket's attributes
        int i = 1;
        for (Ticket ticket : tickets) {
            Optional<Booking> booking = bookingRepository.findById(ticket.getBooking().getId());
            if (booking.isPresent()) {
                ticket.setBooking(booking.get());
            } else {
                throw new IllegalStateException("Ticket#" + i +
                    " references Booking#" + ticket.getBooking().getId() +
                    ", which does not exist");
            }

            i++;
        }

        return List.of(tickets);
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
