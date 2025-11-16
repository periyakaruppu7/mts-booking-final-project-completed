package com.example.mts.booking.service;

import com.example.mts.booking.entity.Booking;
import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.entity.User;
import com.example.mts.booking.exception.BusinessRuleException;
import com.example.mts.booking.exception.ResourceNotFoundException;
import com.example.mts.booking.repository.BookingRepository;
import com.example.mts.booking.repository.ShowTimeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ShowTimeRepository showTimeRepository;

    public List<String> getBookedSeats(Long showTimeId) {
        log.debug("Fetching booked seats for showtime: {}", showTimeId);
        List<Booking> bookings = bookingRepo.findByShowTimeId(showTimeId);
        List<String> bookedSeats = new ArrayList<>();

        for (Booking b : bookings) {
            if (b.getSeats() != null) {
                bookedSeats.addAll(Arrays.asList(b.getSeats().split(",")));
            }
        }
        return bookedSeats;
    }

    @Transactional
    public Booking saveBooking(Long showtimeId, String seats, int amount, User user) {
        String userEmail = user != null ? user.getEmail() : "unknown";
        log.info("Creating booking for user: {}, showtime: {}", userEmail, showtimeId);

        // Validate input
        validateBookingRequest(showtimeId, seats, amount, user);

        ShowTime st = showTimeRepository.findById(showtimeId)
                .orElseThrow(() -> new ResourceNotFoundException("ShowTime", showtimeId));

        // Check if booking is allowed for this showtime
        if (!st.isBookingAllowed()) {
            throw new BusinessRuleException(
                    "Booking is not allowed for this showtime. The show has either started or is starting within 30 minutes.");
        }

        // Check seat availability
        validateSeatAvailability(showtimeId, seats);

        Booking booking = new Booking();
        booking.setShowTime(st);
        booking.setSeats(seats);
        booking.setAmount(amount);
        booking.setUser(user);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus("CONFIRMED");

        Booking savedBooking = bookingRepo.save(booking);

        // Send email asynchronously
        sendBookingConfirmationEmail(savedBooking);

        log.info("Booking created successfully with id: {}", savedBooking.getId());
        return savedBooking;
    }

    private void validateBookingRequest(Long showtimeId, String seats, int amount, User user) {
        if (showtimeId == null) {
            throw new BusinessRuleException("Showtime ID is required");
        }
        if (seats == null || seats.trim().isEmpty()) {
            throw new BusinessRuleException("At least one seat must be selected");
        }
        if (amount <= 0) {
            throw new BusinessRuleException("Invalid amount");
        }
        if (user == null) {
            throw new BusinessRuleException("User must be logged in");
        }
    }

    private void validateSeatAvailability(Long showtimeId, String seats) {
        List<String> requestedSeats = Arrays.asList(seats.split(","));
        List<String> bookedSeats = getBookedSeats(showtimeId);

        List<String> alreadyBooked = requestedSeats.stream()
                .filter(bookedSeats::contains)
                .collect(Collectors.toList());

        if (!alreadyBooked.isEmpty()) {
            throw new BusinessRuleException("Seats already booked: " + alreadyBooked);
        }
    }

    @Async
    public CompletableFuture<Void> sendBookingConfirmationEmail(Booking booking) {
        try {
            emailService.sendBookingConfirmation(
                    booking.getUser().getEmail(),
                    booking.getShowTime().getMovie().getTitle(),
                    booking.getShowTime().getTheater().getName(),
                    booking.getShowTime().getDate() + " " + booking.getShowTime().getTime(),
                    booking.getSeats(),
                    booking.getAmount());
            log.debug("Booking confirmation email sent for booking: {}", booking.getId());
        } catch (Exception e) {
            log.error("Failed to send booking confirmation email for booking: {}", booking.getId());
            log.error("Email sending error: ", e);
        }
        return CompletableFuture.completedFuture(null);
    }

    public List<Booking> getBookingsByUser(Long userId) {
        log.debug("Fetching bookings for user: {}", userId);
        return bookingRepo.findByUserId(userId);
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepo.findById(id);
    }

}