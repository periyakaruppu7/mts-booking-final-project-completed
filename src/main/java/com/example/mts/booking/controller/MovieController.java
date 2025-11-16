package com.example.mts.booking.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.mts.booking.entity.Movie;
import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.entity.User;
import com.example.mts.booking.service.BookingService;
import com.example.mts.booking.service.MovieService;
import com.example.mts.booking.service.ShowTimeService;

import jakarta.servlet.http.HttpSession;

@Controller
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private ShowTimeService showTimeService;

    @Autowired
    private BookingService bookingService;

    // Book Now Page
    @GetMapping("/movie/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        Movie movie = movieService.getMovieById(id);
        List<ShowTime> showtimes = showTimeService.getShowTimesByMovie(id);

        // Add booking allowed status to each showtime
        showtimes.forEach(showTime -> {
            // We'll handle this in Thymeleaf using the entity method
        });

        model.addAttribute("movie", movie);
        model.addAttribute("showtimes", showtimes);
        return "book-movie";
    }

    @GetMapping("/book-seats/{showtimeId}")
    public String bookSeats(@PathVariable Long showtimeId, Model model, HttpSession session) {

        ShowTime showTime = showTimeService.getShowTimeById(showtimeId);

        // Check if booking is allowed for this showtime
        if (!showTime.isBookingAllowed()) {
            model.addAttribute("error",
                    "Booking is not allowed for this showtime. The show has either started or is starting within 30 minutes.");
            model.addAttribute("movie", showTime.getMovie());
            model.addAttribute("showtimes", showTimeService.getShowTimesByMovie(showTime.getMovie().getId()));
            return "book-movie";
        }

        model.addAttribute("showtime", showTime);

        // Get already booked seats
        List<String> bookedSeats = bookingService.getBookedSeats(showtimeId);
        model.addAttribute("bookedSeats", bookedSeats);

        return "select-seats";
    }

    @PostMapping("/confirm-booking")
    public String confirmBooking(@RequestParam Long showtimeId,
            @RequestParam String selectedSeats,
            HttpSession session,
            Model model) {

        ShowTime showTime = showTimeService.getShowTimeById(showtimeId);

        // Price Calculation
        int price = 0;
        for (String seat : selectedSeats.split(",")) {
            if (seat.startsWith("P"))
                price += 300;
            else if (seat.startsWith("G"))
                price += 200;
            else
                price += 150;
        }

        // Store temporarily in session (will be saved after payment success)
        session.setAttribute("showtimeId", showtimeId);
        session.setAttribute("selectedSeats", selectedSeats);
        session.setAttribute("totalAmount", price);

        // Send data to confirm page
        model.addAttribute("showTime", showTime);
        model.addAttribute("seats", selectedSeats);
        model.addAttribute("total", price);

        return "confirm-booking";
    }

}
