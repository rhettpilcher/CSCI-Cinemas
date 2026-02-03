package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.data.embeddable.MovieGenre;
import com.csci4050.csci_cinemas.model.data.embeddable.MpaaRating;
import com.csci4050.csci_cinemas.model.util.MovieStats;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Min;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.search.engine.backend.types.ObjectStructure;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.FullTextField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.GenericField;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.Indexed;
import org.hibernate.search.mapper.pojo.mapping.definition.annotation.IndexedEmbedded;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.URL;
import org.springframework.lang.Nullable;

/**
 * A film
 */
@Entity
@Indexed
@Table(name = "movies")
public class Movie extends BaseCsciCinemasEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movie_id")
    private long id;

    /**
     * The name of the movie
     */
    @Column(nullable = false)
    @Length(min = 1, max = 64)
    @FullTextField
    private String title;

    /**
     * The genre tags of the movie, like {@code "Sci-Fi"}
     */
    @Column(name = "genre")
    @ElementCollection(targetClass = MovieGenre.class)
    @CollectionTable(name = "movie_genres", joinColumns = @JoinColumn(name = "movie_id"))
    @Enumerated(EnumType.STRING)
    @GenericField
    @Fetch(FetchMode.JOIN)
    private List<MovieGenre> genres;

    /**
     * The name of the person who directed the movie
     */
    @Column(nullable = false)
    @Length(max = 32)
    @FullTextField
    private String director;

    /**
     * The name of the person who produced the movie, if any
     */
    @Length(max = 32)
    @FullTextField
    private String producer;

    /**
     * A brief description of the movie
     */
    @Column(nullable = false)
    @Length(min = 1, max = 512)
    @FullTextField
    private String synopsis;

    /**
     * The names of the people who starred in the movie
     */
    @Column(nullable = false)
    @IndexedEmbedded(structure = ObjectStructure.NESTED)
    @ManyToMany
    @JoinTable(
        name = "movie_actors",
        joinColumns = @JoinColumn(name = "movie_id"),
        inverseJoinColumns = @JoinColumn(name = "actor_id")
    )
    @Fetch(FetchMode.JOIN)
    private List<Actor> cast;

    /**
     * The duration of the movie in minutes
     */
    @Column(nullable = false)
    @Min(1)
    private int minutesOfRuntime;

    /**
     * A URL to the movie's trailer picture
     */
    @URL(protocol = "https")
    private String trailerPicUrl;

    /**
     * A URL to the movie's trailer video
     */
    @URL(protocol = "https")
    private String trailerVidUrl;

    /**
     * The movie's MPAAS-US Rating ({@link MpaaRating})
     */
    @Enumerated(EnumType.STRING)
    private MpaaRating mpaaRating;

    /**
     * The {@link Showing}s where the movie is being played, in ascending order to the future
     */
    @IndexedEmbedded(structure = ObjectStructure.NESTED)
    @OneToMany(mappedBy = "movie")
    @Fetch(FetchMode.JOIN)
    private List<Showing> showings;

    /**
     * User reviews of the movie
     */
    @OneToMany(mappedBy = "movie")
    private List<Review> reviews;

    /**
     * The movie's stats
     */
    @Transient
    private MovieStats stats = null;

    /**
     * Instantiates an uninitialized {@code Movie}.
     */
    public Movie() {}

    /**
     * Instantiates a {@code Movie}.
     *
     * @param title the name of the movie
     * @param genres the genre tags of the movie, like {@code "Sci-Fi"}
     * @param director the name of the person who directed the movie
     * @param producer the name of the person who produced the movie, if any
     * @param synopsis a brief description of the movie
     * @param cast the names of the people who starred in the movie
     * @param minutesOfRuntime the duration of the movie in minutes
     * @param trailerPicUrl the URL to the movie's trailer picture
     * @param trailerVidUrl the URL to the movie's trailer video
     * @param mpaaRating the movie's MPAA Rating ({@link MpaaRating})
     */
    public Movie(String title, List<MovieGenre> genres, String director, String producer, String synopsis,
        List<Actor> cast, int minutesOfRuntime, String trailerPicUrl, String trailerVidUrl,
        MpaaRating mpaaRating) {
        this.title = title;
        this.genres = genres;
        this.director = director;
        this.producer = producer;
        this.synopsis = synopsis;
        this.cast = cast;
        this.minutesOfRuntime = minutesOfRuntime;
        this.trailerPicUrl = trailerPicUrl;
        this.trailerVidUrl = trailerVidUrl;
        this.mpaaRating = mpaaRating;
        this.reviews = new ArrayList<>();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getProducer() {
        return producer;
    }

    public void setProducer(String producer) {
        this.producer = producer;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public String getTrailerPicUrl() {
        return trailerPicUrl;
    }

    public void setTrailerPicUrl(String trailerPicUrl) {
        this.trailerPicUrl = trailerPicUrl;
    }

    public String getTrailerVidUrl() {
        return trailerVidUrl;
    }

    public void setTrailerVidUrl(String trailerVidUrl) {
        this.trailerVidUrl = trailerVidUrl;
    }

    public MpaaRating getMpaaRating() {
        return mpaaRating;
    }

    public void setMpaaRating(MpaaRating mpaaRating) {
        this.mpaaRating = mpaaRating;
    }

    public List<Showing> getShowings() {
        return showings;
    }

    public void setShowings(List<Showing> showings) {
        this.showings = showings;
    }

    public int getMinutesOfRuntime() {
        return minutesOfRuntime;
    }

    public void setMinutesOfRuntime(int minutesOfRuntime) {
        this.minutesOfRuntime = minutesOfRuntime;
    }

    public List<Actor> getCast() {
        return cast;
    }

    public void setCast(List<Actor> cast) {
        this.cast = cast;
    }

    public List<MovieGenre> getGenres() {
        return genres;
    }

    public void setGenres(List<MovieGenre> genres) {
        this.genres = genres;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    public void setReviews(List<Review> reviews) {
        this.reviews = reviews;
    }

    /**
     * Gets the average rating of the movie, based on its {@link Review}s.
     * @return the average rating of the movie, based on its {@link Review}s.
     */
    public float getAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            return 0;
        }

        float rating = 0;
        for (Review r : reviews) {
            rating += r.getRating();
        }
        return rating / reviews.size();
    }

    /**
     * Creates a star rating {@code String} from the average rating of the movie, rounded. If
     *
     * @return a star rating string such as "★★★☆☆" for a 3-star movie
     */
    public String getStarRatingString() {
        float rating = getAverageRating();
        int rounded = Math.round(rating);
        StringBuilder starRating = new StringBuilder();

        starRating.append("★".repeat(Math.max(0, rounded)));
        starRating.append("☆".repeat(Math.max(0, 5- rounded)));

        return starRating.toString();
    }

    /**
     * Creates a rating {@code String} from a concatenation of the {@link #getAverageRating()} and
     * {@link #getStarRatingString()}.
     *
     * @return a concatenation of the {@link #getAverageRating()} and
     * {@link #getStarRatingString()} strings in format {@code #.# ★★★☆☆} if reviews exist for the
     * movie, else {@code No reviews yet}
     */
    public String getRatingString() {
        if (reviews == null || reviews.isEmpty()) {
            return "No reviews yet";
        }
        return String.format("%.1f %s", getAverageRating(), getStarRatingString());
    }

    /**
     * Creates a runtime {@code String} from the movie's total runtime.
     *
     * @return a runtime {@code String} of format {@code #h #m} from the movie's total runtime
     */
    public String getRuntimeString() {
        int hours = this.minutesOfRuntime / 60;
        int minutes = this.minutesOfRuntime % 60;
        return String.format("%dh %dm", hours, minutes);
    }

    /**
     * Gets a comma-separated list of the movie's cast members' names.
     * @return a comma-separated list of the movie's cast members' names
     */
    public String getFmtCastList() {
        return String.join(", ", cast.stream().map(Actor::getName).toList());
    }

    /**
     * Gets a comma-separated list of the movie's genres.
     * @return a comma-separated list of the movie's genres
     */
    public String getFmtGenresList() {
        return String.join(", ", genres.stream().map(MovieGenre::toValue).toList());
    }

    /**
     * Updates the provided information for {@code this} {@code Movie}.
     *
     * @param title if provided, the new name of the movie to update
     * @param genres if provided, the new genre tags of the movie, like {@code "Sci-Fi"}
     * @param director if provided, the new name of the person who directed the movie
     * @param producer if provided, the new name of the person who produced the movie, if any
     * @param synopsis if provided, the new, brief description of the movie
     * @param cast if provided, the new names of the people who starred in the movie
     * @param minutesOfRuntime if provided, the new duration of the movie in minutes
     * @param trailerPicUrl if provided, the new URL to the movie's trailer picture
     * @param trailerVidUrl if provided, the new URL to the movie's trailer video
     * @param mpaaRating if provided, the movie's new MPAA Rating ({@link MpaaRating})
     */
    public void update(
        @Nullable String title,
        @Nullable List<MovieGenre> genres,
        @Nullable String director,
        @Nullable String producer,
        @Nullable String synopsis,
        @Nullable List<Actor> cast,
        @Nullable Integer minutesOfRuntime,
        @Nullable String trailerPicUrl,
        @Nullable String trailerVidUrl,
        @Nullable MpaaRating mpaaRating
    ) {
        if (title != null && !title.isEmpty()) {
            this.setTitle(title);
        }

        if (genres != null && !genres.isEmpty()) {
            this.setGenres(genres);
        }

        if (director != null && !director.isEmpty()) {
            this.setDirector(director);
        }

        if (producer != null) {
            this.setProducer(producer);
        }

        if (synopsis != null && !synopsis.isEmpty()) {
            this.setSynopsis(synopsis);
        }

        if (cast != null && !cast.isEmpty()) {
            this.setCast(cast);
        }

        if (minutesOfRuntime != null) {
            this.setMinutesOfRuntime(minutesOfRuntime);
        }

        if (trailerPicUrl != null && !trailerPicUrl.isEmpty()) {
            this.setTrailerPicUrl(trailerPicUrl);
        }

        if (trailerVidUrl != null && !trailerVidUrl.isEmpty()) {
            this.setTrailerVidUrl(trailerVidUrl);
        }

        if (mpaaRating != null) {
            this.setMpaaRating(mpaaRating);
        }
    }

    public MovieStats getStats() {
        return stats;
    }

    public void setStats(MovieStats stats) {
        this.stats = stats;
    }

    /**
     * Removes all showings from {@code this} {@code Movie} that are archived.
     */
    public void removeAllArchivedShowings() {
        List<Showing> remainingShowings = new ArrayList<>();
        for (Showing showing : showings) {
            if (!showing.isArchived()) {
                remainingShowings.add(showing);
            }
        }

        this.setShowings(remainingShowings);
    }

    /**
     * Removes all showings from {@code this} {@code Movie} that occur before the provided
     * time.
     *
     * @param time the instant all remaining showings must start at or after
     */
    public void removeAllShowingsBefore(Instant time) {
        List<Showing> remainingShowings = new ArrayList<>();
        for (Showing showing : showings) {
            if (!showing.getShowtime().getStart().isBefore(time)) {
                remainingShowings.add(showing);
            }
        }

        this.setShowings(remainingShowings);
    }
}
