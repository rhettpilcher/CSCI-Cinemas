package com.csci4050.csci_cinemas.controller;

import com.csci4050.csci_cinemas.model.data.embeddable.MovieGenre;
import com.csci4050.csci_cinemas.model.data.embeddable.MpaaRating;
import com.csci4050.csci_cinemas.model.data.embeddable.TimeRange;
import com.csci4050.csci_cinemas.model.data.embeddable.UserRole;
import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.Promotion;
import com.csci4050.csci_cinemas.model.data.entity.Review;
import com.csci4050.csci_cinemas.model.data.entity.Showing;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.ReviewRepository;
import com.csci4050.csci_cinemas.service.MovieService;
import com.csci4050.csci_cinemas.service.PromotionService;
import com.csci4050.csci_cinemas.service.ShowingService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Movie-related webpage requests controller
 */
@Controller
public class MovieController {
    private final MovieRepository movieRepository;
    private final MovieService movieService;
    private final ShowingService showingService;
    private final PromotionService promotionService;
    private final AuditoriumRepository auditoriumRepository;
    private final ReviewRepository reviewRepository;

    public MovieController(MovieRepository movieRepository, MovieService movieService,
            ShowingService showingService, PromotionService promotionService,
            AuditoriumRepository auditoriumRepository, ReviewRepository reviewRepository
    ) {
        this.movieRepository = movieRepository;
        this.movieService = movieService;
        this.showingService = showingService;
        this.promotionService = promotionService;
        this.auditoriumRepository = auditoriumRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/movies/browse")
    public String browse(
        Model model,
        @AuthenticationPrincipal User loggedInUser,
        @RequestParam(required = false) String query,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateFrom,
        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dateTo,
        @RequestParam(required = false) String[] genres
    ) {
        // By default, list all movies currently being shown
        List<Movie> movies;

        // Only add attributes for filters/params that have been included
        Instant showingsStartAfter = null;
        if (dateFrom != null) {
            model.addAttribute("dateFrom", dateFrom);
            showingsStartAfter = LocalDateTime.of(dateFrom, LocalTime.of(0,0,0))
                .atZone(ZoneId.of("America/New_York")).toInstant();
        }

        Instant showingsStartBefore = null;
        if (dateTo != null) {
            model.addAttribute("dateTo", dateTo);
            showingsStartBefore = LocalDateTime.of(dateTo, LocalTime.of(23, 59, 59))
                .atZone(ZoneId.of("America/New_York")).toInstant();
        }

        List<MovieGenre> moviesHaveGenres = new ArrayList<>();
        if (genres != null) {
            for (String genre : genres) {
                moviesHaveGenres.add(MovieGenre.forValue(genre));
            }
        }

        model.addAttribute("selectedGenres", moviesHaveGenres);

        if (query != null && !query.isEmpty()) {
            model.addAttribute("query", query);
        }

        if (dateTo == null && dateFrom == null) {
            if ((query != null && !query.isEmpty()) && !moviesHaveGenres.isEmpty()) { // Query and genres
                movies = movieService.searchWithFilters(query, moviesHaveGenres);
            } else if (query != null && !query.isEmpty()) { // Query and no genres
                movies = movieService.search(query);
            } else if (!moviesHaveGenres.isEmpty()) { // No query and genres
                movies = movieService.searchWithGenres(moviesHaveGenres);
            } else { // No query and no genres
                movies = movieRepository.findAllUnarchived();
            }
        } else {
            if ((query != null && !query.isEmpty()) && !moviesHaveGenres.isEmpty()) { // Query and genres
                movies = movieService.searchWithFilters(query, showingsStartAfter, showingsStartBefore,
                    moviesHaveGenres);
            } else if (query != null && !query.isEmpty()) { // Query and no genres
                movies = movieService.searchWithShowingsBetween(query, showingsStartAfter, showingsStartBefore);
            } else if (!moviesHaveGenres.isEmpty()) { // No query and genres
                movies = movieService.searchWithFilters(showingsStartAfter, showingsStartBefore,
                    moviesHaveGenres);
            } else { // No query and no genres
                movies = movieService.searchWithShowingsBetween(showingsStartAfter, showingsStartBefore);
            }
        }

        // Filter displayed showings (only if non-admin)
        for (Movie movie : movies) {
            List<Showing> filteredShowings = movie.getShowings();
            if (filteredShowings != null) {
                filteredShowings = ShowingService.filter(filteredShowings, new TimeRange(
                        showingsStartAfter, showingsStartBefore), false, false,
                    5);
                movie.setShowings(filteredShowings);
            }
        }

        model.addAttribute("movieGenres", MovieGenre.values());
        model.addAttribute("movies", movies);
        return "web/movies/browse-movies";
    }

    @GetMapping("/movie/details")
    public String movieDetails(
        Model model,
        @AuthenticationPrincipal User loggedInUser,
        @RequestParam long movieId,
        @RequestParam(required = false) String view
    ) {
        Movie movie = movieService.getWithStats(movieId);
        List<Showing> showings = showingService.getAllUpcomingWithStats(movieId);
        List<Promotion> promotions = promotionService.getAllForMovieWithStats(movieId);
        List<Auditorium> availableAuditoriums = auditoriumRepository.findAllAvailable();

        Review authoredReview = null;
        List<Review> nonAuthoredReviews = reviewRepository.findAllForMovie(movieId);
        if (loggedInUser != null) {
            Optional<Review> possibleReview = reviewRepository.findUserReviewFor(movieId, loggedInUser.getId());
            nonAuthoredReviews = reviewRepository.findAllOtherReviewsFor(movieId, loggedInUser.getId());

            if (possibleReview.isPresent()) {
                authoredReview = possibleReview.get();
            }
        }

        String castString = movie.getFmtCastList();

        if (loggedInUser != null && loggedInUser.getRole() != UserRole.ADMIN) {
            showings = ShowingService.filter(showings, false, false, false);
        }

        model.addAttribute("movie", movie);
        model.addAttribute("showings", showings);
        model.addAttribute("castString", castString);
        model.addAttribute("promotions", promotions);
        model.addAttribute("availableAuditoriums", availableAuditoriums);
        model.addAttribute("movieGenres", MovieGenre.getNames());
        model.addAttribute("mpaaRatings", MpaaRating.getNames());
        model.addAttribute("authoredReview", authoredReview);
        model.addAttribute("nonAuthoredReviews", nonAuthoredReviews);

        model.addAttribute("user", loggedInUser);

        // Display the correct page sections
        if (view == null || view.equals("addShowing")) {
            model.addAttribute("view", "addShowing");
        } else {
            model.addAttribute("view", "editMovie");
        }

        // Add initialized objects for form mapping
        Review newReview = new Review();
        newReview.setMovie(movie);
        newReview.setAuthor(loggedInUser);
        newReview.setRating(5.0f);

        Showing newShowing = new Showing();
        newShowing.setMovie(movie);

        Promotion newPromo = new Promotion();
        newPromo.setMovie(movie);

        model.addAttribute("newReview", newReview);
        model.addAttribute("newShowing", newShowing);
        model.addAttribute("newPromo", newPromo);

        int numRatings = reviewRepository.countAllForMovie(movie.getId());
        if (numRatings > 0) {
            float avgRating = reviewRepository.avgRatingForMovie(movie.getId());
            model.addAttribute("avgRating", avgRating);
        }
        model.addAttribute("numRatings", numRatings);

        return "web/movies/movie-details";
    }

}
