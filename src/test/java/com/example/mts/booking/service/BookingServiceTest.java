package com.example.mts.booking.service;

import com.example.mts.booking.entity.Booking;
import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.entity.User;
import com.example.mts.booking.repository.BookingRepository;
import com.example.mts.booking.repository.ShowTimeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepo;

    @Mock
    private EmailService emailService;

    @Mock
    private ShowTimeRepository showTimeRepository;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private ShowTime showTime;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail("john@example.com");

        showTime = new ShowTime();
        showTime.setId(10L);
        
        showTime.setDate(LocalDate.now());
        
    }

    // ----------------------------------------------------------------------
    // SIMPLE TEST 1 — getBookedSeats()
    // ----------------------------------------------------------------------
    @Test
    void testGetBookedSeats() {

        Booking b1 = new Booking();
        b1.setSeats("A1,A2");

        Booking b2 = new Booking();
        b2.setSeats("B1");

        when(bookingRepo.findByShowTimeId(10L))
                .thenReturn(Arrays.asList(b1, b2));

        List<String> result = bookingService.getBookedSeats(10L);

        assertThat(result).containsExactlyInAnyOrder("A1", "A2", "B1");
    }

    // ----------------------------------------------------------------------
    // SIMPLE TEST 2 — saveBooking() success
    // ----------------------------------------------------------------------

    @Test
    void testGetBookingById() {

        Booking b = new Booking();
        b.setId(5L);

        when(bookingRepo.findById(5L))
                .thenReturn(Optional.of(b));

        Optional<Booking> result = bookingService.getBookingById(5L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(5L);
    }
}
