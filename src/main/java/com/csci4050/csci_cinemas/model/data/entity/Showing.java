package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.data.converter.Boolean2dArrayConverter;
import com.csci4050.csci_cinemas.model.data.embeddable.TicketPrice;
import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.util.ShowingStats;
import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import org.hibernate.search.mapper.pojo.automaticindexing.ReindexOnUpdate;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.IndexedEmbedded;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.IndexingDependency;

/**
 * A single showing of a movie
 */
@Entity
@Table(name = "showings")
public class Showing extends BaseCsciCinemasEntity implements TemporalShiftable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "showing_id")
    private long id;

    /**
     * The {@link Movie} being displayed at the showing
     */
    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    @IndexingDependency(reindexOnUpdate = ReindexOnUpdate.SHALLOW)
    private Movie movie;

    /**
     * The {@link Auditorium} the showing is in
     */
    @ManyToOne
    @JoinColumn(name = "auditorium_id")
    private Auditorium auditorium;

    /**
     * The start and end time of the showing
     */
    @IndexedEmbedded
    @Embedded
    private TimeRange showtime;

    /**
     * A 2D array of booleans corresponding to the seat label array of the
     * {@link Auditorium} the
     * showing is in. Here, {@code true} indicates the seat is vacant and
     * {@code false} represents
     * it's been reserved already.
     */
    @Convert(converter = Boolean2dArrayConverter.class)
    @Column(columnDefinition = "json", nullable = false)
    private boolean[][] seatVacancies;

    /**
     * The price of tickets for the showing
     */
    @Embedded
    private TicketPrice prices;

    /**
     * The {@link Booking}s for the showing
     */
    @OneToMany(mappedBy = "showing")
    private Set<Booking> bookings;

    /**
     * The {@code Showing}'s statistics
     */
    @Transient
    private ShowingStats stats = null;

    /**
     * Instantiates an uninitialized {@code Showing}.
     */
    public Showing() {
    }

    /**
     * Instantiates a {@code Showing}.
     *
     * @param movie      the {@link Movie} being displayed at the showing
     * @param auditorium the {@link Auditorium} the showing is in
     * @param showtime   the start and end time of the showing
     * @param prices     the price of tickets for the showing
     */
    public Showing(Movie movie, Auditorium auditorium, TimeRange showtime, TicketPrice prices) {
        this.movie = movie;
        this.auditorium = auditorium;
        this.showtime = showtime;
        this.seatVacancies = prepareVacancyMap(auditorium.getSeats());
        this.prices = prices;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Auditorium getAuditorium() {
        return auditorium;
    }

    public void setAuditorium(Auditorium auditorium) {
        this.auditorium = auditorium;
    }

    public TimeRange getShowtime() {
        return showtime;
    }

    /**
     * Gets the showtime of {@code this} {@code Showing} formatted as
     * {@code hh:mma 'on' LLLL d, yyyy}.
     * 
     * @return the showtime of {@code this} {@code Showing} formatted as
     *         {@code hh:mma 'on' LLLL d, yyyy}
     */
    public String getShowtimeStr() {
        DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("h:mma 'on' LLLL d, yyyy");
        LocalDateTime ldt = LocalDateTime.ofInstant(
                getShowtime().getStart(), ZoneId.of("America/New_York"));
        return ldt.format(dtFormatter);
    }

    /**
     * Gets the showtime of {@code this} {@code Showing} formatted as
     * {@code hh:mma M/d}.
     *
     * @return the showtime of {@code this} {@code Showing} formatted as
     *         {@code hh:mma M/d}
     */
    public String getShortShowtimeStr() {
        DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("M/d 'at' h:mma");
        LocalDateTime ldt = LocalDateTime.ofInstant(
            getShowtime().getStart(), ZoneId.of("America/New_York"));
        return ldt.format(dtFormatter);
    }

    public void setShowtime(TimeRange showtime) {
        this.showtime = showtime;
    }

    public boolean[][] getSeatVacancies() {
        return seatVacancies;
    }

    public void setSeatVacancies(boolean[][] seatVacancies) {
        this.seatVacancies = seatVacancies;
    }

    public TicketPrice getPrices() {
        return prices;
    }

    public void setPrices(TicketPrice prices) {
        this.prices = prices;
    }

    public Set<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(Set<Booking> bookings) {
        this.bookings = bookings;
    }

    /**
     * Calculates the number of occupied seats in {@code this} showing's auditorium.
     * 
     * @return the number of occupied seats in {@code this} showing's auditorium
     */
    public int getFillAmount() {
        if (seatVacancies == null) {
            return 0;
        }

        int fillAmount = 0;
        for (int i = 0; i < seatVacancies.length; i++) {
            for (int j = 0; j < seatVacancies[i].length; j++) {
                if (!seatVacancies[i][j]) {
                    fillAmount++;
                }
            }
        }

        return fillAmount;
    }

    /**
     * Calculates the remaining capacity of {@code this} showing's auditorium.
     * 
     * @return the number of vacant seats left in {@code this} showing's auditorium
     */
    public int getRemainingCapacity() {
        return this.auditorium.getCapacity() - this.getFillAmount();
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        this.showtime.shift(fromReference, toReference);
    }

    /**
     * Prepares a completely vacant vacancy map for the auditorium with labels
     * {@code auditoriumLabels}.
     * 
     * @param auditoriumLabels the 2D array of seat labels describing the auditorium
     *                         to create a
     *                         vacancy map for
     * @return a vacancy map matching the shape of {@code auditoriumLabels} with
     *         every seat marked
     *         as vacant
     */
    public static boolean[][] prepareVacancyMap(String[][] auditoriumLabels) {
        boolean[][] vacancyMap = new boolean[auditoriumLabels.length][];

        for (int i = 0; i < auditoriumLabels.length; i++) {
            vacancyMap[i] = new boolean[auditoriumLabels[i].length];

            for (int j = 0; j < auditoriumLabels[i].length; j++) {
                vacancyMap[i][j] = true;
            }
        }

        return vacancyMap;
    }

    public ShowingStats getStats() {
        return stats;
    }

    public void setStats(ShowingStats stats) {
        this.stats = stats;
    }
}
