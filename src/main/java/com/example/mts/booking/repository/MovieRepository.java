package com.example.mts.booking.repository;

import com.example.mts.booking.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    
    List<Movie> findByTitleContainingIgnoreCaseOrderByTitleAsc(String keyword);
    
    List<Movie> findAllByOrderByTitleAsc();
    
    boolean existsByTitleIgnoreCase(String title);
    
    @Query("SELECT COUNT(s) > 0 FROM ShowTime s WHERE s.movie.id = :movieId AND EXISTS (SELECT b FROM Booking b WHERE b.showTime = s)")
    boolean existsByMovieIdAndHasBookings(@Param("movieId") Long movieId);
}