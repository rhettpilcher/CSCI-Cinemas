package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.data.embeddable.SeatLocation;
import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.util.Seat;
import com.csci4050.csci_cinemas.model.util.ShowingStats;
import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides {@link Showing} functionalities
 */
@Service
public class ShowingService {
    // Injected dependencies\
    private final ShowingRepository showingRepository;
    private final BookingService bookingService;
    private final MovieRepository movieRepository;
    private final AuditoriumRepository auditoriumRepository;
    private final StatsService statsService;

    /**
     * Injection-ready {@code ShowingService} constructor.
     */
    public ShowingService(ShowingRepository showingRepository, BookingService bookingService,
        MovieRepository movieRepository, AuditoriumRepository auditoriumRepository,
        StatsService statsService
    ) {
        this.showingRepository = showingRepository;
        this.bookingService = bookingService;
        this.movieRepository = movieRepository;
        this.auditoriumRepository = auditoriumRepository;
        this.statsService = statsService;
    }

    /**
     * Gets a 2D array of {@link Seat}s for the specified showing.
     * @param showingId the ID of the showing whose seats to retrieve
     *
     * @return a 2D array of {@link Seat}s for the specified showing
     * @throws EntityNotFoundException if a {@code Showing} could not be found with ID
     */
    public Seat[][] getAuditoriumSeatsFor(long showingId) throws EntityNotFoundException {
        Optional<Showing> showing = showingRepository.findById(showingId);
        if (showing.isEmpty()) {
            throw new EntityNotFoundException("Showing with ID '" + showingId + "' could not be found");
        }

        boolean[][] seatVacancies = showing.get().getSeatVacancies();
        String[][] seatLabels = showing.get().getAuditorium().getSeats();
        Seat[][] seats = new Seat[seatVacancies.length][];

        for (int i = 0; i < seatVacancies.length; i++) {
            seats[i] = new Seat[seatVacancies[i].length];
            for (int j = 0; j < seatVacancies[i].length; j++) {
                seats[i][j] = new Seat(seatLabels[i][j], new SeatLocation(i, j), seatVacancies[i][j]);
            }
        }

        return seats;
    }

    /**
     * Gets all upcoming showings for the movie and bundles them with their stats.
     * @param movieId the ID of the movie to retrieve showings for
     *
     * @return the showings for the desired movie bundled alongside their stats
     */
    public List<Showing> getAllUpcomingWithStats(long movieId) {
        List<Showing> showings = showingRepository.findAllFor(movieId);

        for (Showing showing : showings) {
            ShowingStats stats = statsService.getShowingStats(showing.getId());
            showing.setStats(stats);
        }

        return showings;
    }

    /**
     * Validates and persists the provided {@link Showing}.
     *
     * @param newShowing the new {@link Showing} to validate and persist
     * @param movieId the ID of the {@link Movie} the {@link Showing} is for
     *
     * @return the created {@link Showing}
     *
     * @throws EntityNotFoundException if a {@link Movie} or {@link Auditorium} could not be found
     * with their provided IDs
     * @throws IllegalStateException if the desired showtime conflicts with another showing in the
     * desired auditorium
     * @throws ConstraintViolationException if any of the provided information is invalid
     */
    public Showing createShowing(Showing newShowing, long movieId) throws EntityNotFoundException, IllegalStateException,
        ConstraintViolationException
    {
        long auditoriumId = newShowing.getAuditorium().getId();
        TimeRange showtime = newShowing.getShowtime();

        Optional<Movie> movie = movieRepository.findById(movieId);
        if (movie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }
        newShowing.setMovie(movie.get());

        Optional<Auditorium> auditorium = auditoriumRepository.findById(auditoriumId);
        if (auditorium.isEmpty()) {
            throw new EntityNotFoundException("Auditorium with ID '" + auditoriumId + "' could not be found");
        }
        newShowing.setAuditorium(auditorium.get());

        newShowing.setSeatVacancies(Showing.prepareVacancyMap(auditorium.get().getSeats()));

        // Ensure the showing doesn't overlap with another in that same auditorium
        List<Showing> conflicts = showingRepository.findAllConflictingFor(showtime, auditorium.get().getId());
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException("Desired showtime conflicts with another in the "
                + "desired auditorium");
        }

        showingRepository.save(newShowing);
        return newShowing;
    }

    /**
     * Archives the specified showing and all its bookings.
     * @param showingId the ID of the {@link Showing} to archive
     *
     * @throws EntityNotFoundException if a {@code Showing} could not be found with ID
     * {@code showingId}
     *
     * @return the {@code Showing} that was archived
     */
    @Transactional
    public Showing archiveShowing(long showingId) {
        Optional<Showing> showing = showingRepository.findById(showingId);
        if (showing.isEmpty()) {
            throw new EntityNotFoundException("Showing with ID '" + showingId + "' could not be found");
        }

        Showing archivedShowing = showing.get();

        // Archive all bookings
        for (Booking booking : archivedShowing.getBookings()) {
            bookingService.archiveBooking(booking.getId());
        }

        archivedShowing.setArchived(true);
        showingRepository.save(archivedShowing);
        return showing.get();
    }

    /**
     * Filters out all showings that do not meet the provided criteria.
     *
     * @param showings the showings to filter
     * @param keepFull whether to keep showings that have no remaining seats
     * @param keepArchived whether to keep showings that are archived
     * @param keepPast whether to keep showings that have already started
     *
     * @return only showings from the provided list that meet the provided criteria
     */
    public static List<Showing> filter(
        List<Showing> showings, boolean keepFull, boolean keepArchived, boolean keepPast
    ) {
        List<Showing> remainingShowings = new ArrayList<>();
        Instant now = Instant.now();
        for (Showing showing : showings) {
            boolean isFull = showing.getRemainingCapacity() <= 0;
            boolean isArchived = showing.isArchived();
            boolean isPast = showing.getShowtime().getStart().isBefore(now);

            boolean keepAsFull = keepFull || !isFull;
            boolean keepAsArchived = keepArchived || !isArchived;
            boolean keepAsPast = keepPast || !isPast;

            if (keepAsFull && keepAsArchived && keepAsPast) {
                remainingShowings.add(showing);
            }
        }

        return remainingShowings;
    }

    public static List<Showing> filter(List<Showing> showings, TimeRange startsWithin,
        boolean keepFull, boolean keepArchived, int maxToKeep) {
        List<Showing> remainingShowings = new ArrayList<>();

        boolean showingsLeftToAdd = !showings.isEmpty();
        int i = 0;
        while (showingsLeftToAdd) {
            Showing showing = showings.get(i);
            boolean isFull = showing.getRemainingCapacity() <= 0;
            boolean isArchived = showing.isArchived();
            boolean isTooEarly = startsWithin.getStart() != null && showing.getShowtime().getStart().isBefore(startsWithin.getStart());
            boolean isTooLate = startsWithin.getEnd() != null && showing.getShowtime().getStart().isAfter(startsWithin.getEnd());

            boolean keepAsFull = keepFull || !isFull;
            boolean keepAsArchived = keepArchived || !isArchived;
            boolean keepAsCurrent = !isTooEarly && !isTooLate;

            if (keepAsFull && keepAsArchived && keepAsCurrent) {
                remainingShowings.add(showing);
            }

            i++;
            showingsLeftToAdd = remainingShowings.size() < maxToKeep && i < showings.size();
        }

        return remainingShowings;
    }
}
