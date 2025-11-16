package com.example.mts.booking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendBookingConfirmation(String toEmail, String movieName, String theater, String time, String seats, int amount) {

        String subject = "✅ Booking Confirmed - " + movieName;
        String message = "Your ticket has been booked successfully!\n\n" +
                "🎬 Movie: " + movieName + "\n" +
                "🏢 Theater: " + theater + "\n" +
                "⏱ Show Time: " + time + "\n" +
                "💺 Seats: " + seats + "\n" +
                "💰 Amount Paid: ₹" + amount + "\n\n" +
                "Enjoy your movie! 🍿";

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(toEmail);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
    }
}
