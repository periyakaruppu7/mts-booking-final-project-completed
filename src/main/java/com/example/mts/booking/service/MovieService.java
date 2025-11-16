package com.example.mts.booking.service;

import com.example.mts.booking.entity.Movie;
import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.exception.BusinessRuleException;
import com.example.mts.booking.exception.ResourceNotFoundException;
import com.example.mts.booking.repository.MovieRepository;
import com.example.mts.booking.repository.ShowTimeRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MovieService {

    private static final Logger log = LoggerFactory.getLogger(MovieService.class);

    @Autowired
    private MovieRepository movieRepo;

    @Autowired
    private ShowTimeRepository showTimeRepo;

    // ---------------------------
    // GET ALL MOVIES
    // ---------------------------
    @Cacheable("movies")
    public List<Movie> getAllMovies() {
        log.debug("Fetching all movies");
        return movieRepo.findAllByOrderByTitleAsc();
    }

    // ---------------------------
    // SEARCH MOVIES
    // ---------------------------
    public List<Movie> searchMovies(String keyword) {
        log.debug("Searching for movies with keyword: {}", keyword);
        return movieRepo.findByTitleContainingIgnoreCaseOrderByTitleAsc(keyword);
    }

    // ---------------------------
    // GET MOVIE BY ID
    // ---------------------------
    @Cacheable(value = "movies", key = "#id")
    public Movie getMovieById(Long id) {
        log.debug("Fetching movie id {}", id);
        return movieRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", id));
    }

    // ---------------------------
    // SAVE MOVIE
    // ---------------------------
    @CacheEvict(value = "movies", allEntries = true)
    public Movie saveMovie(Movie movie) {
        validateMovie(movie);

        try {
            return movieRepo.save(movie);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("A movie with this title already exists");
        } catch (Exception e) {
            throw new BusinessRuleException("Failed to save movie");
        }
    }

    // ---------------------------
    // DELETE MOVIE
    // ---------------------------
    @Transactional
    @CacheEvict(value = "movies", allEntries = true)
    public void deleteMovie(Long movieId) {

        Movie movie = movieRepo.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie", movieId));

        // 1. Check upcoming showtimes
        List<ShowTime> upcoming = showTimeRepo.findByDateGreaterThanEqualOrderByDateAscTimeAsc(LocalDate.now())
                .stream()
                .filter(st -> st.getMovie().getId().equals(movieId))
                .toList();

        if (!upcoming.isEmpty()) {
            throw new BusinessRuleException(
                    "Cannot delete movie with upcoming showtimes. Delete showtimes first."
            );
        }

        // 2. Check bookings
        boolean hasBookings = showTimeRepo.existsBookingsForShowtime(movieId);
        if (hasBookings) {
            throw new BusinessRuleException(
                    "Cannot delete movie with existing bookings"
            );
        }

        // 3. Delete showtimes
        showTimeRepo.deleteByMovieId(movieId);

        // 4. Delete movie
        movieRepo.delete(movie);
        log.info("Movie deleted id {}", movieId);
    }


    // ---------------------------
    // UTILITY
    // ---------------------------
    public boolean existsByTitle(String title) {
        return movieRepo.existsByTitleIgnoreCase(title);
    }

    // ---------------------------
    // VALIDATION
    // ---------------------------
    private void validateMovie(Movie movie) {

        if (movie.getTitle() == null || movie.getTitle().trim().isEmpty()) {
            throw new BusinessRuleException("Movie title is required");
        }

        if (movie.getGenre() == null || movie.getGenre().trim().isEmpty()) {
            throw new BusinessRuleException("Movie genre is required");
        }

        if (movie.getTitle().length() > 255) {
            throw new BusinessRuleException("Movie title too long");
        }

        if (movie.getDescription() != null && movie.getDescription().length() > 1000) {
            throw new BusinessRuleException("Description too long");
        }
    }
}
