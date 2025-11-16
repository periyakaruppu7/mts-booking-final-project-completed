package com.example.mts.booking.service;

import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.exception.BusinessRuleException;
import com.example.mts.booking.exception.ResourceNotFoundException;
import com.example.mts.booking.repository.ShowTimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ShowTimeService {

    @Autowired
    private ShowTimeRepository showTimeRepo;

    // Get all showtimes
    public List<ShowTime> getAllShowTimes() {
        return showTimeRepo.findAll();
    }

    public ShowTime getShowTimeById(Long id) {
        return showTimeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowTime", id));
    }

    public List<ShowTime> getShowTimesByMovie(Long movieId) {
        return showTimeRepo.findByMovieId(movieId);
    }

    public void saveShowTime(ShowTime showTime) {
        validateShowTime(showTime);
        showTimeRepo.save(showTime);
    }

    public void updateShowTime(Long id, ShowTime updated) {
        ShowTime existing = getShowTimeById(id);

        if (existing.isPastShowtime()) {
            throw new BusinessRuleException("Cannot modify past showtimes");
        }

        validateShowTime(updated);

        existing.setMovie(updated.getMovie());
        existing.setTheater(updated.getTheater());
        existing.setDate(updated.getDate());
        existing.setTime(updated.getTime());
        existing.setAvailableSeats(updated.getAvailableSeats());
        existing.setPrice(updated.getPrice());

        showTimeRepo.save(existing);
    }

    public void deleteShowTime(Long id) {
        ShowTime st = getShowTimeById(id);

        if (st.isPastShowtime()) {
            throw new BusinessRuleException("Cannot delete past showtimes");
        }

        if (showTimeRepo.existsBookingsForShowtime(id)) {
            throw new BusinessRuleException("Cannot delete showtime with existing bookings");
        }

        showTimeRepo.deleteById(id);
    }

    public List<ShowTime> getUpcomingShowTimes() {
        return showTimeRepo.findByDateGreaterThanEqualOrderByDateAscTimeAsc(LocalDate.now());
    }

    public List<ShowTime> getPastShowTimes() {
        return showTimeRepo.findByDateLessThan(LocalDate.now());
    }

    public List<ShowTime> getTodayShowTimes() {
        return showTimeRepo.findByDate(LocalDate.now());
    }

    // VALIDATION
    private void validateShowTime(ShowTime st) {
        LocalDate today = LocalDate.now();

        if (st.getDate() == null || st.getTime() == null || st.getMovie() == null || st.getTheater() == null) {
            throw new BusinessRuleException("Invalid showtime details");
        }

        if (st.getDate().isBefore(today)) {
            throw new BusinessRuleException("Cannot create showtime in the past");
        }

        if (st.getDate().isEqual(today) && st.isPastShowtime()) {
            throw new BusinessRuleException("Cannot create showtime at a past time today");
        }

        // CREATE duplicate-check
        if (st.getId() == null) {
            List<ShowTime> dups = showTimeRepo.findByMovieAndTheaterAndDateAndTime(
                    st.getMovie(), st.getTheater(), st.getDate(), st.getTime());

            if (!dups.isEmpty()) {
                throw new BusinessRuleException("A showtime already exists at this date & time");
            }
        }
    }
}
