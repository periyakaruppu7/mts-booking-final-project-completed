package com.example.mts.booking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "showtimes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ShowTime {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "theater_id")
    private Theater theater;

    private LocalDate date;
    private String time; // You can change to LocalTime later
    private Integer availableSeats;
    private Double price;

    // Check if showtime is past
    public boolean isPastShowtime() {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) return true;
        if (date.isEqual(today)) {
            return parseTime().isBefore(LocalTime.now());
        }
        return false;
    }

    // Convert "10:30 AM" → LocalTime
    private LocalTime parseTime() {
        try {
            String[] p = time.split(" ");
            String[] hm = p[0].split(":");

            int h = Integer.parseInt(hm[0]);
            int m = Integer.parseInt(hm[1]);

            if (p.length > 1 && p[1].equalsIgnoreCase("PM") && h < 12) h += 12;
            if (p.length > 1 && p[1].equalsIgnoreCase("AM") && h == 12) h = 0;

            return LocalTime.of(h, m);
        } catch (Exception e) {
            return LocalTime.now(); // fallback
        }
    }

    public LocalDateTime getShowDateTime() {
        return LocalDateTime.of(date, parseTime());
    }

    public boolean isBookingAllowed() {
        return getShowDateTime().isAfter(LocalDateTime.now().plusMinutes(30));
    }
}
