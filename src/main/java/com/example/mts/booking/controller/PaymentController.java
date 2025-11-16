package com.example.mts.booking.controller;

import com.example.mts.booking.entity.Booking;
import com.example.mts.booking.entity.User;
import com.example.mts.booking.service.BookingService;
import com.example.mts.booking.service.PDFService;
import com.example.mts.booking.service.ShowTimeService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import java.util.Optional;

@Controller
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    @Value("${razorpay.key_id}")
    private String keyId;

    @Value("${razorpay.key_secret}")
    private String keySecret;

    private final ShowTimeService showTimeService;
    private final BookingService bookingService;

    @Autowired
    private PDFService pdfService;

    public PaymentController(ShowTimeService showTimeService, BookingService bookingService) {
        this.showTimeService = showTimeService;
        this.bookingService = bookingService;
    }

    // ============================================================
    // SHOW PAYMENT PAGE — NOW WITH SAFETY CHECK + SESSION STORE
    // ============================================================
    @PostMapping("/payment")
    public String paymentPage(@RequestParam Long showtimeId,
            @RequestParam String seats,
            @RequestParam int total,
            Model model,
            HttpSession session) {

        log.info("Opening payment page for showtime ID: {}", showtimeId);

        // ❌ SAFETY CHECK: Prevent empty seat bookings
        if (seats == null || seats.trim().isEmpty()) {
            log.warn("Seat selection missing, redirecting to home.");
            return "redirect:/home?error=selectSeats";
        }

        // ✔ Store in session for /save-booking
        session.setAttribute("showtimeId", showtimeId);
        session.setAttribute("selectedSeats", seats);
        session.setAttribute("totalAmount", total);

        // ✔ Add data to model for payment UI
        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("seats", seats);
        model.addAttribute("total", total);
        model.addAttribute("key", keyId);

        return "payment";
    }

    // ============================================================
    // CREATE RAZORPAY ORDER
    // ============================================================
    @PostMapping("/create-order")
    @ResponseBody
    public String createOrder(@RequestParam int amount) throws Exception {

        log.info("Creating Razorpay order for amount: {}", amount);

        try {
            RazorpayClient client = new RazorpayClient(keyId, keySecret);

            JSONObject orderReq = new JSONObject();
            orderReq.put("amount", amount * 100); // convert to paise
            orderReq.put("currency", "INR");
            orderReq.put("payment_capture", 1);

            Order order = client.orders.create(orderReq);

            String orderId = order.get("id").toString();
            log.info("Razorpay order created successfully: {}", orderId);

            return order.toString(); // ✅ MUST RETURN

        } catch (Exception e) {
            log.error("Error creating Razorpay order: ", e);
            throw e; // still allowed because method signature has `throws Exception`
        }
    }

    // ============================================================
    // SAVE BOOKING AFTER SUCCESSFUL PAYMENT
    // ============================================================
    @PostMapping("/save-booking")
    public String saveBooking(HttpSession session) {

        log.info("Saving booking after payment success.");

        Long showtimeId = (Long) session.getAttribute("showtimeId");
        String seats = (String) session.getAttribute("selectedSeats");
        Integer total = (Integer) session.getAttribute("totalAmount");
        User user = (User) session.getAttribute("loggedUser");

        // ❌ Safety: user must be logged in
        if (user == null) {
            log.warn("User session expired during booking save.");
            return "redirect:/login";
        }

        // ❌ Safety: prevent empty bookings
        if (showtimeId == null || seats == null || seats.trim().isEmpty() || total == null) {
            log.error("Invalid booking data in session.");
            return "redirect:/home?error=sessionExpired";
        }

        try {
            bookingService.saveBooking(showtimeId, seats, total, user);

            // Clear session temporary data
            session.removeAttribute("showtimeId");
            session.removeAttribute("selectedSeats");
            session.removeAttribute("totalAmount");

            return "redirect:/booking-history?success";

        } catch (Exception e) {
            log.error("Booking save failed: ", e);
            return "redirect:/booking-history?error=failed";
        }
    }

    // ============================================================
    // DOWNLOAD TICKET (PDF WITH IMAGE)
    // ============================================================
    @GetMapping("/download-ticket/{id}")
    public ResponseEntity<byte[]> downloadTicket(@PathVariable Long id) {

        log.info("Downloading ticket PDF for booking {}", id);

        try {
            Optional<Booking> bookingOpt = bookingService.getBookingById(id);

            if (bookingOpt.isEmpty()) {
                log.warn("Booking not found for id {}", id);
                return ResponseEntity.notFound().build();
            }

            Booking booking = bookingOpt.get();
            byte[] pdfBytes;

            try {
                pdfBytes = pdfService.generateTicket(booking);
            } catch (Exception e) {
                log.error("Ticket image PDF failed, falling back to simple version", e);
                pdfBytes = pdfService.generateSimpleTicket(booking);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "ticket-" + id + ".pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("PDF generation failed: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(("Error generating PDF: " + e.getMessage()).getBytes());
        }
    }

    // ============================================================
    // SIMPLE PDF ALWAYS WORKS (FALLBACK)
    // ============================================================
    @GetMapping("/download-ticket-simple/{id}")
    public ResponseEntity<byte[]> downloadSimpleTicket(@PathVariable Long id) {

        log.info("Downloading simple PDF ticket for id {}", id);

        try {
            Optional<Booking> bookingOpt = bookingService.getBookingById(id);

            if (bookingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Booking booking = bookingOpt.get();
            byte[] pdfBytes = pdfService.generateSimpleTicket(booking);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "ticket-" + id + ".pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Simple PDF generation failed: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
