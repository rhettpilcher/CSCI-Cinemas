package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.data.embeddable.AgeGroup;
import com.csci4050.csci_cinemas.model.data.embeddable.TicketPrice;
import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.data.entity.Booking;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.data.entity.Ticket;
import com.csci4050.csci_cinemas.model.util.CinemaStats;
import com.csci4050.csci_cinemas.model.util.MovieStats;
import com.csci4050.csci_cinemas.model.util.PromoStats;
import com.csci4050.csci_cinemas.model.util.ShowingStats;
import com.csci4050.csci_cinemas.repository.BookingRepository;
import com.csci4050.csci_cinemas.repository.PromotionRepository;
import com.csci4050.csci_cinemas.repository.ShowingRepository;
import com.csci4050.csci_cinemas.repository.TicketRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Serves cinema statistics for administrators
 */
@Service
public class StatsService {
    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;
    private final ShowingRepository showingRepository;
    private final PromotionRepository promotionRepository;
    private final UserRepository userRepository;

    /**
     * Injection-ready {@code StatsService} constructor.
     */
    public StatsService(TicketRepository ticketRepository, BookingRepository bookingRepository,
        ShowingRepository showingRepository, PromotionRepository promotionRepository,
        UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.bookingRepository = bookingRepository;
        this.showingRepository = showingRepository;
        this.promotionRepository = promotionRepository;
        this.userRepository = userRepository;
    }

    public CinemaStats getCinemaStats() {
        float totalRevenue = getTotalRevenue();
        int totalNumBookings = bookingRepository.countAllUnarchived();
        float revenueToDate = getTotalRevenue(TimeRange.thisYear());
        int bookingsToDate = bookingRepository.countAllWithin(TimeRange.thisYear());
        float avgLifetimeValue = getAvgLifetimeValue();
        float avgNumLifetimeBookings = getAvgNumLifetimeBookings();
        float avgShowingFillPercent = getAvgFillPcOfShowings();
        float avgRevenuePerShowing = getAvgRevenuePerShowing();
        float avgNumTixPerBooking = getAvgNumTixPerBooking();
        float avgRevenuePerBooking = getAvgRevenuePerBooking();

        return new CinemaStats(totalRevenue, totalNumBookings, revenueToDate, bookingsToDate,
            avgLifetimeValue, avgNumLifetimeBookings, avgShowingFillPercent, avgRevenuePerShowing,
            avgNumTixPerBooking, avgRevenuePerBooking
        );
    }

    /**
     * Gets a bundle of statistics for the promo with the given ID.
     * @param promoId the ID of the promo whose statistics to collect
     *
     * @return a bundle of statistics for the showing with the given ID
     */
    public PromoStats getPromoStats(long promoId) {
        float revenueGenerated = getRevenueGeneratedByPromo(promoId);
        float percentUsing = getPcUsingPromo(promoId);
        int numUses = getNumBookingsUsingPromo(promoId);
        return new PromoStats(revenueGenerated, percentUsing, numUses);
    }

    /**
     * Gets a bundle of statistics for the showing with the given ID.
     * @param showingId the ID of the showing whose statistics to collect
     *
     * @return a bundle of statistics for the showing with the given ID
     */
    public ShowingStats getShowingStats(long showingId) {
        Optional<Showing> showing = showingRepository.findById(showingId);
        float fillPercent = 0f;
        int seatsLeft = 0;
        if (showing.isPresent()) {
            Showing showingInstance = showing.get();
            int totalCapacity = showingInstance.getAuditorium().getCapacity();
            seatsLeft = totalCapacity - showingInstance.getFillAmount();
            fillPercent = showingInstance.getFillAmount() / (float)totalCapacity;
        }

        float totalRevenue = getRevenueForShowing(showingId);
        int bookingsMade = bookingRepository.countAllForShowing(showingId);

        return new ShowingStats(totalRevenue, fillPercent, seatsLeft, bookingsMade);
    }

    /**
     * Gets a bundle of statistics for the movie with the given ID.
     * @param movieId the ID of the movie whose statistics to collect
     *
     * @return a bundle of statistics for the movie with the given ID
     */
    public MovieStats getMovieStats(long movieId) {
        float totalRevenue = getTotalRevenue(movieId);
        float avgRevPerBooking = getAvgRevenuePerBooking(movieId);
        float avgRevPerShowing = getAvgRevenuePerShowing(movieId);

        HashMap<AgeGroup, Float> ageGroupDistribution = getTicketAgeDistributionForMovie(movieId);
        float percentChildTix = ageGroupDistribution.get(AgeGroup.CHILD);
        float percentAdultTix = ageGroupDistribution.get(AgeGroup.ADULT);
        float percentSeniorTix = ageGroupDistribution.get(AgeGroup.SENIOR);

        int numBookings = bookingRepository.countAllWithinForMovie(movieId);
        float avgFillPercent = getAvgFillPcOfShowings(movieId);

        return new MovieStats(
          totalRevenue, avgRevPerBooking, avgRevPerShowing, percentChildTix, percentAdultTix,
            percentSeniorTix, numBookings, avgFillPercent
        );
    }

    /**
     * Gets the average number of tickets purchased per booking, all time.
     *
     * @return the average number of tickets purchased per booking, all time, using natural rounding
     */
    public int getAvgNumTixPerBooking() {
        int numBookings = bookingRepository.countAllUnarchived();
        if (numBookings == 0) {
            return 0;
        }
        return (int)Math.round(ticketRepository.countAllUnarchived() / (double)numBookings);
    }

    /**
     * Gets the average number of tickets purchased per booking within a time range.
     * @param timeRange the time range to calculate the average within
     *
     * @return the average number of tickets purchased per booking within the provided time range
     */
    public int getAvgNumTixPerBooking(TimeRange timeRange) {
        int numBookings = bookingRepository.countAllWithin(timeRange);
        if (numBookings == 0) {
            return 0;
        }
        return (int)Math.round(ticketRepository.countAllWithin(timeRange) / (double)numBookings);
    }

    /**
     * Gets the average number of tickets purchased per booking within a time range for a movie.
     *
     * @param timeRange the time range to calculate the average within
     * @param movieId the id of the movie to filter tickets by
     *
     * @return the average number of tickets purchased per booking within the provided time range
     * for the given movie
     */
    public int getAvgNumTixPerShowing(TimeRange timeRange, long movieId) {
        int numBookings = bookingRepository.countAllWithinForMovie(timeRange, movieId);
        if (numBookings == 0) {
            return 0;
        }
        return (int)Math.round(
            ticketRepository.countAllWithinForMovie(timeRange, movieId) / (double)numBookings);
    }

    /*
        - Total revenue in time range
        - For movie
     */

    /**
     * Gets the total revenue for the cinema, all time.
     * @return the total revenue for the cinema, all time
     */
    public float getTotalRevenue() {
        List<Booking> bookings = bookingRepository.findAllUnarchived();
        return calculateTotalRevenue(bookings);
    }

    /**
     * Gets the total revenue for the cinema, all time.
     * @param timeRange the time range to filter bookings by
     *
     * @return the total revenue for the cinema, all time
     */
    public float getTotalRevenue(TimeRange timeRange) {
        List<Booking> bookings = bookingRepository.findAllWithin(timeRange);
        return calculateTotalRevenue(bookings);
    }

    /**
     * Gets the total revenue for the cinema for the desired movie in the desired time range.
     *
     * @param timeRange the time range to filter bookings by
     * @param movieId the movie whose bookings to look at
     *
     * @return the total revenue for the cinema, all time
     */
    public float getTotalRevenue(TimeRange timeRange, long movieId) {
        List<Booking> bookings = bookingRepository.findAllWithinForMovie(timeRange, movieId);
        return calculateTotalRevenue(bookings);
    }

    /**
     * Gets the total revenue for the cinema, all time.
     *
     * @param movieId the movie whose bookings to look at
     *
     * @return the total revenue for the cinema, all time
     */
    public float getTotalRevenue(long movieId) {
        List<Booking> bookings = bookingRepository.findAllWithinForMovie(movieId);
        return calculateTotalRevenue(bookings);
    }

    /**
     * Calculate the total revenue generated by the provided list of bookings.
     *
     * @param bookings the list of {@link Booking}s whose generated revenue to calculate
     * @return the total revenue generated by the provided list of bookings
     */
    private static float calculateTotalRevenue(List<Booking> bookings) {
        // Each booking can have its own prices, so we must handle them separately
        float totalRevenue = 0;
        for (Booking booking : bookings) {
            Set<Ticket> tickets = booking.getTickets();
            TicketPrice prices = booking.getShowing().getPrices();

            // If a promo was used for the booking, apply its discount to the base prices of the
            // showing the booking is for
            if (booking.getPromotionUsed() != null) {
                prices.applyDiscount(booking.getPromotionUsed().getDiscount());
            }

            // For each ticket of the booking, add its price to the revenue
            for (Ticket ticket : tickets) {
                totalRevenue += switch (ticket.getAgeGroup()) {
                    case AgeGroup.CHILD -> prices.getChild();
                    case AgeGroup.SENIOR -> prices.getSenior();
                    default -> prices.getAdult();
                };
            }
        }

        return totalRevenue;
    }

    /**
     * Gets the average revenue per booking, all time.
     * @return the average revenue per booking, throughout all time
     */
    public float getAvgRevenuePerBooking() {
        int numBookings = bookingRepository.countAllUnarchived();
        if (numBookings == 0) {
            return 0f;
        }
        return getTotalRevenue() / numBookings;
    }

    /**
     * Gets the average revenue per booking within a time range.
     * @param timeRange the time range to average revenue within
     *
     * @return the average revenue per booking within the provided {@code timeRange}
     */
    public float getAvgRevenuePerBooking(TimeRange timeRange) {
        int numBookings = bookingRepository.countAllWithin(timeRange);
        if (numBookings == 0) {
            return 0f;
        }
        return getTotalRevenue(timeRange) / numBookings;
    }

    /**
     * Gets the average revenue per booking within a time range.
     *
     * @param timeRange the time range to average revenue within
     * @param movieId the movie whose revenue to look at
     *
     * @return the average revenue per booking within the provided {@code timeRange}
     */
    public float getAvgRevenuePerBooking(TimeRange timeRange, long movieId) {
        int numBookings = bookingRepository.countAllWithinForMovie(timeRange, movieId);
        if (numBookings == 0) {
            return 0f;
        }
        return getTotalRevenue(timeRange, movieId) / numBookings;
    }

    /**
     * Gets the average revenue per booking, all-time.
     *
     * @param movieId the movie whose revenue to look at
     *
     * @return the average revenue per booking for the given movie, all time
     */
    public float getAvgRevenuePerBooking(long movieId) {
        int numBookings = bookingRepository.countAllWithinForMovie(movieId);
        if (numBookings == 0) {
            return 0f;
        }
        return getTotalRevenue(movieId) / numBookings;
    }

    /**
     * Gets the total revenue for the specified showing.
     * @param showingId the showing whose revenue to total
     *
     * @return the total revenue for the specified showing
     */
    public float getRevenueForShowing(long showingId) {
        List<Booking> bookings = bookingRepository.findAllForShowing(showingId);
        return calculateTotalRevenue(bookings);
    }

    /**
     * Gets the number of showings for the provided movie throughout all time.
     * @param movieId the movie whose showings to count
     *
     * @return the number of showings for the provided movie throughout all time
     */
    public int getNumShowingsForMovie(long movieId) {
        return showingRepository.countAllFor(movieId);
    }

    /**
     * Gets the number of showings for the provided movie whose start time falls within the provided
     * time range, inclusive.
     *
     * @param movieId the movie whose showings to count
     * @param timeRange the time range to filter showings by
     *
     * @return the number of showings for the provided movie whose start times fall within the
     * provided time range, inclusive
     */
    public int getNumShowingsForMovie(long movieId, TimeRange timeRange) {
        return showingRepository.countAllForWithin(movieId, timeRange);
    }

    /**
     * Gets the average revenue per showing of all movies.
     *
     * @return the average revenue per showing of a movie
     */
    public float getAvgRevenuePerShowing() {
        int numShowings = showingRepository.countAllUnarchived();
        if (numShowings == 0) {
            return 0f;
        }
        return getTotalRevenue() / numShowings;
    }

    /**
     * Gets the average revenue per showing of the provided movie, considering all showings of it.
     * @param movieId the movie whose average revenue per showing to calculate
     *
     * @return the average revenue per showing of the specified movie
     */
    public float getAvgRevenuePerShowing(long movieId) {
        int numShowings = getNumShowingsForMovie(movieId);
        if (numShowings == 0) {
            return 0f;
        }
        return getTotalRevenue(movieId) / numShowings;
    }

    /**
     * Gets the average revenue per showing of the provided movie, considering only showings whose
     * start times fall within the provided time range, inclusive
     *
     * @param movieId the movie whose average revenue per showing to calculate
     * @param timeRange the time range to filter showings by
     *
     * @return the average revenue per showing of the specified movie within the given time range
     */
    public float getAvgRevenuePerShowing(long movieId, TimeRange timeRange) {
        int numShowings = getNumShowingsForMovie(movieId);
        if (numShowings == 0) {
            return 0f;
        }
        return getTotalRevenue(timeRange, movieId) / numShowings;
    }

    /**
     * Gets the overall age group distribution of tickets.
     * @return a {@link HashMap} of {@link AgeGroup}s to the percentage of tickets they comprise
     */
    public HashMap<AgeGroup, Float> getTicketAgeDistribution() {
        return calculateAgeDistribution(
            ticketRepository.countAllChild(),
            ticketRepository.countAllAdult(),
            ticketRepository.countAllSenior()
        );
    }

    /**
     * Gets the overall age group distribution of tickets for a movie.
     * @param movieId the movie whose tickets to filter by
     *
     * @return a {@link HashMap} of {@link AgeGroup}s to the percentage of tickets they comprise for
     * the provided movie
     */
    public HashMap<AgeGroup, Float> getTicketAgeDistributionForMovie(long movieId) {
        return calculateAgeDistribution(
            ticketRepository.countAllChildForMovie(movieId),
            ticketRepository.countAllAdultForMovie(movieId),
            ticketRepository.countAllSeniorForMovie(movieId)
        );
    }

    /**
     * Gets the overall age group distribution of tickets for a showing.
     * @param showingId the movie whose tickets to filter by
     *
     * @return a {@link HashMap} of {@link AgeGroup}s to the percentage of tickets they comprise for
     * the provided showing
     */
    public HashMap<AgeGroup, Float> getTicketAgeDistributionForShowing(long showingId) {
        return calculateAgeDistribution(
            ticketRepository.countAllChildForShowing(showingId),
            ticketRepository.countAllAdultForShowing(showingId),
            ticketRepository.countAllSeniorForShowing(showingId)
        );
    }

    /**
     * Maps each age group to the percentage of the {@code total} tickets they comprise, given their
     * provided amounts.
     *
     * @param numChild the number of {@code AgeGroup.CHILD}-type tickets that comprise the
     *                 {@code total}
     * @param numAdult the number of {@code AgeGroup.ADULT}-type tickets that comprise the
     *                 {@code total}
     * @param numSenior the number of {@code AgeGroup.SENIOR}-type tickets that comprise the
     *                  {@code total}
     * @return a {@link HashMap} of {@link AgeGroup}s to the percentage of tickets they comprise in
     * the total sum
     */
    private static HashMap<AgeGroup, Float> calculateAgeDistribution(
        int numChild, int numAdult, int numSenior
    ) {
        int total = numChild + numAdult + numSenior;
        HashMap<AgeGroup, Float> distribution = new HashMap<>();
        float pcChild, pcAdult, pcSenior;

        // Avoid divide by 0 errors
        if (total < 1) {
            pcChild = 0f;
            pcAdult = 0f;
            pcSenior = 0f;
        } else {
            pcChild = numChild / (float)total;
            pcAdult = numAdult / (float)total;
            pcSenior = numSenior / (float)total;
        }

        distribution.put(AgeGroup.CHILD, pcChild);
        distribution.put(AgeGroup.ADULT, pcAdult);
        distribution.put(AgeGroup.SENIOR, pcSenior);
        return distribution;
    }

    /**
     * Gets the number of bookings using a promo.
     * @return the number of bookings using a promo
     */
    public int getNumBookingsUsingPromo() {
        return bookingRepository.countAllUsingPromo();
    }

    /**
     * Gets the number of bookings using the specified promo.
     * @param promoId the promotion to filter bookings by
     *
     * @return the number of bookings using the provided promo
     */
    public int getNumBookingsUsingPromo(long promoId) {
        return bookingRepository.countAllUsingPromo(promoId);
    }

    /**
     * Gets the percentage of bookings for the given promo's movie that use the promo.
     * @param promoId the promotion to calculate the usage frequency of
     *
     * @return the percentage of bookings for the given promo's movie that use the promo
     */
    public float getPcUsingPromo(long promoId) {
        Optional<Promotion> promo = promotionRepository.findById(promoId);
        if (promo.isEmpty()) {
            return 0f;
        }

        int numBookings = bookingRepository
            .countAllWithinForMovie(promo.get().getMovie().getId());;
        return getNumBookingsUsingPromo(promoId) / (float)numBookings;
    }

    /**
     * Gets the total revenue generated by the given promotion.
     * @param promoId the promotion whose generated revenue to calculate
     *
     * @return the total revenue generated by the given promotion
     */
    public float getRevenueGeneratedByPromo(long promoId) {
        List<Booking> bookings = bookingRepository.findAllUsingPromo(promoId);
        return calculateTotalRevenue(bookings);
    }

    /**
     * Gets the average fill percentage of all showings.
     *
     * @return the average auditorium fill percentage of all showings
     */
    public float getAvgFillPcOfShowings() {
        List<Showing> showings = showingRepository.findAllUnarchived();
        return calculateAvgFillPcOfShowings(showings);
    }

    /**
     * Gets the average fill percentage of all showings within the given time range.
     * @param timeRange the time range to filter showings by when calculating the fill percentage
     *
     * @return the average fill percentage of all showings within the given time range
     */
    public float getAvgFillPcOfShowings(TimeRange timeRange) {
        List<Showing> showings = showingRepository.findAllWithin(timeRange);
        return calculateAvgFillPcOfShowings(showings);
    }

    /**
     * Gets the average fill percentage of all showings for the given movie within the given time
     * range.
     *
     * @param timeRange the time range to filter showings by when calculating the fill percentage
     * @param movieId the movie to filter showings by
     *
     * @return the average fill percentage of all showings of the given movie within the given time
     * range
     */
    public float getAvgFillPcOfShowings(TimeRange timeRange, long movieId) {
        List<Showing> showings = showingRepository.findAllWithinFor(timeRange, movieId);
        return calculateAvgFillPcOfShowings(showings);
    }

    /**
     * Gets the average fill percentage of all showings for the given movie.
     *
     * @param movieId the movie to filter showings by
     *
     * @return the average fill percentage of all showings of the given movie
     */
    public float getAvgFillPcOfShowings(long movieId) {
        List<Showing> showings = showingRepository.findAllFor(movieId);
        return calculateAvgFillPcOfShowings(showings);
    }

    /**
     * Calculates the average fill percent of the auditoriums for the provided showings.
     * @param showings the showings whose fill percentage to average
     *
     * @return the average fill percent of the auditoriums for the provided showings
     */
    private float calculateAvgFillPcOfShowings(List<Showing> showings) {
        float runningTotalPc = 0;
        int totalShowings = 0;

        for (Showing showing : showings) {
            int capacity = showing.getAuditorium().getCapacity();
            int ticketCount = ticketRepository.countAllForShowing(showing.getId());
            runningTotalPc += ticketCount / (float)capacity;
            totalShowings++;
        }

        if (totalShowings == 0) {
            return 0f;
        }

        return runningTotalPc / (float)totalShowings;
    }

    /**
     * Gets the average lifetime value of (revenue generated by) a user.
     * @return the average lifetime value of (revenue generated by) a single user
     */
    public float getAvgLifetimeValue() {
        // Don't care about deactivated or suspended users here
        return getTotalRevenue() / (float)userRepository.countAll();
    }

    /**
     * Gets the average lifetime number of bookings made by a user.
     * @return the average number of bookings made by a single user
     */
    public float getAvgNumLifetimeBookings() {
        return bookingRepository.countAllUnarchived() / (float)userRepository.countAll();
    }

    /**
     * Calculates the average number of bookings a user will make over their account's lifetime.
     * @return the average number of bookings a user will make over their account's lifetime
     */
    public int getAverageNumLifetimeBookings() {
        return (int)Math.round(
            bookingRepository.countAllUnarchived() / (float)userRepository.countAll());
    }
}
