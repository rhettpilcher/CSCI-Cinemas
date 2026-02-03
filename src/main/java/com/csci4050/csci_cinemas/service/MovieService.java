package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.model.data.embeddable.MovieGenre;
import com.csci4050.csci_cinemas.model.data.entity.Actor;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.repository.ActorRepository;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.search.engine.search.query.SearchResult;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.session.SearchSession;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service providing {@link Movie}-related functionalities
 */
@Service
public class MovieService {
    // Injected dependencies
    private final MovieRepository movieRepository;
    private final ShowingService showingService;
    private final StatsService statsService;
    private final EntityManager entityManager;
    private final ActorRepository actorRepository;

    /**
     * Injection-ready {@code MovieService} constructor.
     */
    public MovieService(MovieRepository movieRepository, ShowingService showingService,
        StatsService statsService, EntityManager entityManager, ActorRepository actorRepository
    ) {
        this.movieRepository = movieRepository;
        this.showingService = showingService;
        this.statsService = statsService;
        this.entityManager = entityManager;
        this.actorRepository = actorRepository;
    }

    /**
     * Gets the Movie with the specified ID and bundles it with its stats.
     * @param movieId the ID of the movie to retrieve
     *
     * @return the desired movie with its stats bundled alongside it
     * @throws EntityNotFoundException if a movie could not be found with the provided ID
     */
    public Movie getWithStats(long movieId) throws EntityNotFoundException {
        Optional<Movie> movie = movieRepository.findById(movieId);
        if (movie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }

        Movie movieWithStats = movie.get();
        movieWithStats.setStats(statsService.getMovieStats(movieId));
        return movieWithStats;
    }

    /**
     * Creates and persists a new {@link Movie} with the following information.
     *
     * @param newMovie the new movie to persist
     * @param castString a comma-separated list of cast member names
     *
     * @return the created {@link Movie} instance
     */
    public Movie createMovie(Movie newMovie, String castString) throws ConstraintViolationException {
        // Parse out the cast string
        List<String> castList = List.of(castString.split(","));
        List<Actor> actors = new ArrayList<>();
        for (String name : castList) {
            String trimmedName = name.trim();
            Optional<Actor> foundActor = actorRepository.findByName(trimmedName);
            if (foundActor.isEmpty()) {
                Actor newActor = new Actor(trimmedName);
                actorRepository.save(newActor);
                foundActor = Optional.of(newActor);
            }
            actors.add(foundActor.get());
        }
        newMovie.setCast(actors);

        movieRepository.save(newMovie);
        return newMovie;
    }

    /**
     * Edits the {@link Movie} with ID {@code movieID} with the supplied details.
     *
     * @param movieId the ID of the {@link Movie} whose details are to be updated
     * @param castString a comma-separated list of cast member names
     *
     * @throws ConstraintViolationException if any of the provided details are invalid
     * @throws EntityNotFoundException if a movie could not be found with the provided ID
     */
    public Movie editMovie(Movie editedMovie, long movieId, String castString)
        throws EntityNotFoundException, ConstraintViolationException
    {
        Optional<Movie> originalMovie = movieRepository.findById(movieId);
        if (originalMovie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }

        // Parse out the cast string
        List<String> castList = List.of(castString.split(","));
        List<Actor> actors = new ArrayList<>();
        for (String name : castList) {
            String trimmedName = name.trim();
            Optional<Actor> foundActor = actorRepository.findByName(trimmedName);
            if (foundActor.isEmpty()) {
                Actor newActor = new Actor(trimmedName);
                actorRepository.save(newActor);
                foundActor = Optional.of(newActor);
            }
            actors.add(foundActor.get());
        }
        editedMovie.setCast(actors);
        editedMovie.setMinutesOfRuntime(originalMovie.get().getMinutesOfRuntime());

        originalMovie.get().update(
            editedMovie.getTitle(), editedMovie.getGenres(), editedMovie.getDirector(),
            editedMovie.getProducer(), editedMovie.getSynopsis(), editedMovie.getCast(),
            editedMovie.getMinutesOfRuntime(), editedMovie.getTrailerPicUrl(),
            editedMovie.getTrailerVidUrl(), editedMovie.getMpaaRating()
        );

        movieRepository.save(originalMovie.get());

        return originalMovie.get();
    }

    /**
     * Searches all {@link Movie}s by title, synopsis, director name, producer name,
     * cast member names, with results ranked by prioritization of the same order.
     *
     * @param query the phrase to search the movie index for matches of
     *
     * @return all {@link Movie}s (archived or not) ranked by their match of the provided
     * {@code query}, prioritizing title, synopsis, director name, producer name, then cast member
     * names
     */
    @Transactional
    public List<Movie> search(String query) {
        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.or(
                        f.match()
                            // Bias search results towards title matches, then synopsis, category, and all
                            // other indexed fields
                            .field( "title")
                            .boost(0.70f)
                            .field("synopsis")
                            .boost(0.15f)
                            .field("director")
                            .boost(0.05f)
                            .field("producer")
                            .boost(0.05f)
                            .matching(query)
                            .fuzzy(),
                        f.nested("cast")
                            .add(
                                f.match()
                                    .field("cast.name")
                                    .boost(0.05f)
                                    .matching(query)
                                    .fuzzy(1)
                            ),
                        f.nested("showings")
                            .add(
                                f.range()
                                    .field("showings.showtime.start")
                                    .atLeast(Instant.now())
                            )
                    )
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Searches all unarchived {@link Movie}s, with results including
     * only those containing the genres provided in {@code hasGenres}.
     *
     * @param hasGenres the genres that a movie must have to be included in the search results
     *
     * @return all unarchived {@link Movie}s with showtimes that start between {@code earliestStart}
     * and {@code latestStart}, ranked by their match of the provided {@code query}, prioritizing
     * title, synopsis, director name, producer name, then cast member names
     */
    @Transactional
    public List<Movie> searchWithGenres(@Nullable List<MovieGenre> hasGenres) {
        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.terms()
                        .field("genres")
                        .matchingAny(hasGenres)
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Searches all unarchived {@link Movie}s, with results including
     * only those with showtimes that start between {@code earliestStart} and
     * {@code latestStart} and those containing the genres provided in {@code hasGenres}.
     *
     * @param earliestStart the earliest moment that a movie's showtimes are allowed to start
     * @param latestStart the latest moment that a movie's showtimes are allowed to start
     * @param hasGenres the genres that a movie must have to be included in the search results
     *
     * @return all unarchived {@link Movie}s with showtimes that start between {@code earliestStart}
     * and {@code latestStart}, ranked by their match of the provided {@code query}, prioritizing
     * title, synopsis, director name, producer name, then cast member names
     */
    @Transactional
    public List<Movie> searchWithFilters(
        @Nullable Instant earliestStart,
        @Nullable Instant latestStart,
        @Nullable List<MovieGenre> hasGenres
    ) {
        if (earliestStart == null || (latestStart != null && latestStart.isBefore(earliestStart))) {
            earliestStart = Instant.now();
        }
        Instant finalEarliestStart = earliestStart;

        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.terms()
                        .field("genres")
                        .matchingAny(hasGenres),
                    f.nested("showings")
                        .add(
                            f.range()
                                .field("showings.showtime.start")
                                .between(finalEarliestStart, latestStart)
                        )
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Searches all unarchived {@link Movie}s by title, synopsis, director name, producer name,
     * cast member names, with results ranked by prioritization of the same order. Results include
     * those containing the genres provided in {@code hasGenres}.
     *
     * @param query the phrase to search the movie index for matches of
     * @param hasGenres the genres that a movie must have to be included in the search results
     *
     * @return all unarchived {@link Movie} containing at least one of the provided
     * {@code hasGenres} ranked by their match of the provided {@code query}, prioritizing
     * title, synopsis, director name, producer name, then cast member names
     */
    @Transactional
    public List<Movie> searchWithFilters(
        String query,
        @Nullable List<MovieGenre> hasGenres
    ) {
        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.terms()
                        .field("genres")
                        .matchingAny(hasGenres),
                    f.or(
                        f.match()
                            // Bias search results towards title matches, then synopsis, category, and all
                            // other indexed fields
                            .field( "title")
                            .boost(0.70f)
                            .field("synopsis")
                            .boost(0.15f)
                            .field("director")
                            .boost(0.05f)
                            .field("producer")
                            .boost(0.05f)
                            .matching(query)
                            .fuzzy(),
                        f.nested("cast")
                            .add(
                                f.match()
                                    .field("cast.name")
                                    .boost(0.05f)
                                    .matching(query)
                                    .fuzzy(1)
                            )
                    )
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Searches all unarchived {@link Movie}s by title, synopsis, director name, producer name,
     * cast member names, with results ranked by prioritization of the same order. Results include
     * only those with showtimes that start between {@code earliestStart} and
     * {@code latestStart} and those containing the genres provided in {@code hasGenres}.
     *
     * @param query the phrase to search the movie index for matches of
     * @param earliestStart the earliest moment that a movie's showtimes are allowed to start
     * @param latestStart the latest moment that a movie's showtimes are allowed to start
     * @param hasGenres the genres that a movie must have to be included in the search results
     *
     * @return all unarchived {@link Movie}s with showtimes that start between {@code earliestStart}
     * and {@code latestStart}, ranked by their match of the provided {@code query}, prioritizing
     * title, synopsis, director name, producer name, then cast member names
     */
    @Transactional
    public List<Movie> searchWithFilters(
        String query,
        @Nullable Instant earliestStart,
        @Nullable Instant latestStart,
        @Nullable List<MovieGenre> hasGenres
    ) {
        if (earliestStart == null || (latestStart != null && latestStart.isBefore(earliestStart))) {
            earliestStart = Instant.now();
        }
        Instant finalEarliestStart = earliestStart;

        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.terms()
                        .field("genres")
                        .matchingAny(hasGenres),
                    f.or(
                        f.match()
                            // Bias search results towards title matches, then synopsis, category, and all
                            // other indexed fields
                            .field( "title")
                            .boost(0.70f)
                            .field("synopsis")
                            .boost(0.15f)
                            .field("director")
                            .boost(0.05f)
                            .field("producer")
                            .boost(0.05f)
                            .matching(query)
                            .fuzzy(),
                        f.nested("cast")
                            .add(
                                f.match()
                                    .field("cast.name")
                                    .boost(0.05f)
                                    .matching(query)
                                    .fuzzy(1)
                            )
                    ),
                    f.nested("showings")
                        .add(
                            f.range()
                                .field("showings.showtime.start")
                                .between(finalEarliestStart, latestStart)
                        )
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Searches all unarchived {@link Movie}s by title, synopsis, director name, producer name,
     * cast member names, with results ranked by prioritization of the same order. Results include
     * only those with showtimes that start between {@code earliestStart} and
     * {@code latestStart}.
     *
     * @param earliestStart the earliest moment that a movie's showtimes are allowed to start
     * @param latestStart the latest moment that a movie's showtimes are allowed to start
     *
     * @return all unarchived {@link Movie}s with showtimes that start between {@code earliestStart}
     * and {@code latestStart}, ranked by their match of the provided {@code query}, prioritizing
     * title, synopsis, director name, producer name, then cast member names
     */
    @Transactional
    public List<Movie> searchWithShowingsBetween(
        @Nullable Instant earliestStart,
        @Nullable Instant latestStart
    ) {
        if (earliestStart == null || (latestStart != null && latestStart.isBefore(earliestStart))) {
            earliestStart = Instant.now();
        }
        Instant finalEarliestStart = earliestStart;

        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.nested("showings")
                        .add(
                            f.range()
                                .field("showings.showtime.start")
                                .between(finalEarliestStart, latestStart)
                        )
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Searches all unarchived {@link Movie}s by title, synopsis, director name, producer name,
     * cast member names, with results ranked by prioritization of the same order. Results include
     * only those with showtimes that start between {@code earliestStart} and
     * {@code latestStart}.
     *
     * @param query the phrase to search the movie index for matches of
     * @param earliestStart the earliest moment that a movie's showtimes are allowed to start
     * @param latestStart the latest moment that a movie's showtimes are allowed to start
     *
     * @return all unarchived {@link Movie}s with showtimes that start between {@code earliestStart}
     * and {@code latestStart}, ranked by their match of the provided {@code query}, prioritizing
     * title, synopsis, director name, producer name, then cast member names
     */
    @Transactional
    public List<Movie> searchWithShowingsBetween(
        String query,
        @Nullable Instant earliestStart,
        @Nullable Instant latestStart
    ) {
        if (earliestStart == null || (latestStart != null && latestStart.isBefore(earliestStart))) {
            earliestStart = Instant.now();
        }
        Instant finalEarliestStart = earliestStart;

        SearchSession searchSession = Search.session(entityManager);
        SearchResult<Movie> result = searchSession.search(Movie.class)
            .where( f ->
                f.and(
                    f.match()
                        // Require that the results be unarchived
                        .field( "archived")
                        .matching(false
                        ),
                    f.or(
                        f.match()
                            // Bias search results towards title matches, then synopsis, category, and all
                            // other indexed fields
                            .field( "title")
                            .boost(0.70f)
                            .field("synopsis")
                            .boost(0.15f)
                            .field("director")
                            .boost(0.05f)
                            .field("producer")
                            .boost(0.05f)
                            .matching(query)
                            .fuzzy(),
                        f.nested("cast")
                            .add(
                                f.match()
                                    .field("cast.name")
                                    .boost(0.05f)
                                    .matching(query)
                                    .fuzzy(1)
                            )
                    ),
                    f.nested("showings")
                        .add(
                            f.range()
                                .field("showings.showtime.start")
                                .between(finalEarliestStart, latestStart)
                        )
                )
            )
            .fetchAll();

        return result.hits();
    }

    /**
     * Archives the specified movie and all its showings.
     * @param movieId the ID of the {@link Movie} to archive
     *
     * @throws EntityNotFoundException if a {@code Movie} could not be found with ID
     * {@code movieId}
     */
    @Transactional
    public void archiveMovie(long movieId) throws EntityNotFoundException {
        Optional<Movie> movie = movieRepository.findById(movieId);
        if (movie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }

        Movie archivedMovie = movie.get();

        // Archive all future showings
        for (Showing showing : archivedMovie.getShowings()) {
            if (showing.getShowtime().getStart().isAfter(Instant.now())) {
                showingService.archiveShowing(showing.getId());
            }
        }

        archivedMovie.setArchived(true);
        movieRepository.save(archivedMovie);
    }
}
