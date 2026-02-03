package com.csci4050.csci_cinemas.service;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.Review;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import com.csci4050.csci_cinemas.repository.ReviewRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Service;

/**
 * Exposes {@link Review}-related functionalities
 */
@Service
public class ReviewService {
    // Injected dependencies
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;

    /**
     * Injection-ready {@code ReviewService} constructor.
     */
    public ReviewService(ReviewRepository reviewRepository, MovieRepository movieRepository,
        UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    /**
     * Archives the {@link Review} with ID {@code reviewId}.
     *
     * @param reviewId the ID of the {@link Review} to archive
     *
     * @throws EntityNotFoundException if a {@link Review} couldn't be found with the provided ID
     *
     * @return the {@code Review} that was archived
     */
    public Review archiveReview(long reviewId) throws EntityNotFoundException {
        Optional<Review> review = reviewRepository.findById(reviewId);
        if (review.isEmpty()) {
            throw new EntityNotFoundException("Review with ID '" + reviewId + "' not found");
        }

        Review archivedReview = review.get();
        archivedReview.setArchived(true);
        reviewRepository.save(archivedReview);
        return archivedReview;
    }

    /**
     * Edits the {@link Review} with ID {@code reviewId} with the provided details.
     *
     * @param editedReview the new details for the {@link Review}
     * @param movieId the ID of the {@link Movie} the {@link Review} is for
     * @param userId the ID of the {@link User} who wrote the {@link Review}
     *
     * @return the edited {@code Review}
     */
    public Review editReview(Review editedReview, long movieId, long userId) throws
        EntityNotFoundException, ConstraintViolationException
    {
        Optional<Review> originalReview = reviewRepository.findUserReviewFor(movieId, userId);
        if (originalReview.isEmpty()) {
            throw new EntityNotFoundException("Review with ID '" + editedReview.getId() +
                "' could not be found");
        }

        editedReview.setAuthor(originalReview.get().getAuthor());
        editedReview.setMovie(originalReview.get().getMovie());

        if (ArgAssessor.isBlank(editedReview.getText())) {
            editedReview.setText(null);
        }

        originalReview.get().update(editedReview.getRating(), editedReview.getText());

        reviewRepository.save(originalReview.get());
        return originalReview.get();
    }

    /**
     * Validates and persists the given {@link Review}.
     *
     * @param review the review to validate and persist
     * @param movieId the ID of the {@link Movie} the review is for
     * @param userId the ID of the {@link User} who wrote the review
     *
     * @return the ID of the generated review
     * @throws EntityNotFoundException if a {@link User} or {@link Movie} could not be found with
     * their provided IDs
     * @throws ConstraintViolationException if any of the provided details are invalid
     */
    public Review createReview(Review review, long movieId, long userId)
        throws EntityNotFoundException, ConstraintViolationException
    {
        Optional<Review> existingReview = reviewRepository.findUserReviewFor(movieId, userId);
        if (existingReview.isPresent()) {
            throw new IllegalStateException("User already has a review for this movie");
        }

        Optional<Movie> movie = movieRepository.findById(movieId);
        if (movie.isEmpty()) {
            throw new EntityNotFoundException("Movie with ID '" + movieId + "' could not be found");
        }
        review.setMovie(movie.get());

        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new EntityNotFoundException("User with ID '" + userId + "' could not be found");
        }
        review.setAuthor(user.get());

        if (ArgAssessor.isBlank(review.getText())) {
            review.setText(null);
        }

        reviewRepository.save(review);
        return review;
    }
}
