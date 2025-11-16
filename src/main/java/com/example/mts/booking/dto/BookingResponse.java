package com.example.mts.booking.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long bookingId;
    private String movieTitle;
    private String theaterName;
    private String showDate;
    private String showTime;
    private String seats;
    private Integer amount;
    private String status;
    private LocalDateTime bookingDate;
}