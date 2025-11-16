package com.example.mts.booking.repository;

import com.example.mts.booking.entity.Movie;
import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ShowTimeRepository extends JpaRepository<ShowTime, Long> {

    // Basic finds
    List<ShowTime> findByMovieId(Long movieId);
    List<ShowTime> findByTheaterId(Long theaterId);

    // Ordering
    List<ShowTime> findByMovieIdOrderByDateAscTimeAsc(Long movieId);
    List<ShowTime> findByTheaterIdAndDateGreaterThanEqualOrderByDateAscTimeAsc(Long theaterId, LocalDate date);

    // Date-based
    List<ShowTime> findByDate(LocalDate date);
    List<ShowTime> findByDateGreaterThanEqualOrderByDateAscTimeAsc(LocalDate date);
    List<ShowTime> findByDateLessThan(LocalDate date);
    List<ShowTime> findByDateBetweenOrderByDateAscTimeAsc(LocalDate startDate, LocalDate endDate);

    // Duplicate check (CREATE)
    List<ShowTime> findByMovieAndTheaterAndDateAndTime(Movie movie, Theater theater, LocalDate date, String time);

    // Duplicate check (UPDATE)
    @Query("""
            SELECT st FROM ShowTime st
            WHERE st.movie = :movie 
              AND st.theater = :theater 
              AND st.date = :date 
              AND st.time = :time 
              AND st.id <> :excludeId
            """)
    Optional<ShowTime> findDuplicateShowtimeExcludingCurrent(
            @Param("movie") Movie movie,
            @Param("theater") Theater theater,
            @Param("date") LocalDate date,
            @Param("time") String time,
            @Param("excludeId") Long excludeId
    );

    // Check booking existence
    @Query("SELECT COUNT(b) > 0 FROM Booking b WHERE b.showTime.id = :showtimeId")
    boolean existsBookingsForShowtime(@Param("showtimeId") Long showtimeId);

    // Delete operations
    void deleteByMovieId(Long movieId);
    void deleteByMovieIdAndDateLessThan(Long movieId, LocalDate date);
}
