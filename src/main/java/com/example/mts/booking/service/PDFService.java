package com.example.mts.booking.service;

import com.example.mts.booking.entity.Booking;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.net.URL;

@Service
public class PDFService {

    private static final Logger log = LoggerFactory.getLogger(PDFService.class);

    public byte[] generateTicket(Booking booking) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A5, 20, 20, 20, 20);
        PdfWriter.getInstance(doc, output);
        doc.open();

        // Movie Poster with error handling
        String posterUrl = booking.getShowTime().getMovie().getPosterUrl();
        if (posterUrl != null && !posterUrl.isEmpty()) {
            try {
                Image poster = getSafeImage(posterUrl);
                if (poster != null) {
                    poster.scaleToFit(300, 450);
                    poster.setAlignment(Element.ALIGN_CENTER);
                    doc.add(poster);
                    doc.add(new Paragraph(" "));
                }
            } catch (Exception e) {
                log.warn("Could not load movie poster from URL: {}. Continuing without image.", posterUrl);
                // Continue without the image
            }
        }

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
        Font textFont = new Font(Font.FontFamily.HELVETICA, 14);

        // Ticket content
        doc.add(new Paragraph("🎬 " + booking.getShowTime().getMovie().getTitle(), titleFont));
        doc.add(new Paragraph("Cinema: " + booking.getShowTime().getTheater().getName(), textFont));
        doc.add(new Paragraph("Date: " + booking.getShowTime().getDate(), textFont));
        doc.add(new Paragraph("Time: " + booking.getShowTime().getTime(), textFont));
        doc.add(new Paragraph("Seats: " + booking.getSeats(), textFont));
        doc.add(new Paragraph("Amount Paid: ₹" + booking.getAmount(), textFont));
        doc.add(new Paragraph(" "));

        // Generate QR Code with error handling
        try {
            String qrText = "Booking ID: " + booking.getId() + "\nMovie: " + booking.getShowTime().getMovie().getTitle();
            BitMatrix matrix = new MultiFormatWriter().encode(qrText, BarcodeFormat.QR_CODE, 200, 200);
            Image qr = Image.getInstance(MatrixToImageWriter.toBufferedImage(matrix), null);
            qr.setAlignment(Element.ALIGN_CENTER);
            doc.add(qr);
        } catch (Exception e) {
            log.warn("Could not generate QR code: {}", e.getMessage());
            // Continue without QR code
            doc.add(new Paragraph("Booking ID: " + booking.getId(), textFont));
        }

        doc.close();
        return output.toByteArray();
    }

    private Image getSafeImage(String imageUrl) throws Exception {
        // Skip problematic Bing URLs
        if (imageUrl.contains("bing.net") || imageUrl.contains("OIP.")) {
            log.debug("Skipping Bing image URL: {}", imageUrl);
            return null;
        }

        // For other URLs, try to load but with timeout handling
        try {
            URL url = new URL(imageUrl);
            return Image.getInstance(url);
        } catch (Exception e) {
            log.warn("Failed to load image from URL: {}", imageUrl);
            throw e;
        }
    }

    // Alternative method without images (guaranteed to work)
    public byte[] generateSimpleTicket(Booking booking) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A5, 20, 20, 20, 20);
        PdfWriter.getInstance(doc, output);
        doc.open();

        Font titleFont = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
        Font textFont = new Font(Font.FontFamily.HELVETICA, 14);

        // Header
        Paragraph header = new Paragraph("MOVIE TICKET", titleFont);
        header.setAlignment(Element.ALIGN_CENTER);
        doc.add(header);
        doc.add(new Paragraph(" "));

        // Movie details
        doc.add(new Paragraph("🎬 " + booking.getShowTime().getMovie().getTitle(), headerFont));
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Cinema: " + booking.getShowTime().getTheater().getName(), textFont));
        doc.add(new Paragraph("Date: " + booking.getShowTime().getDate(), textFont));
        doc.add(new Paragraph("Time: " + booking.getShowTime().getTime(), textFont));
        doc.add(new Paragraph("Seats: " + booking.getSeats(), textFont));
        doc.add(new Paragraph("Amount: ₹" + booking.getAmount(), textFont));
        doc.add(new Paragraph(" "));

        // Booking ID
        Paragraph bookingId = new Paragraph("Booking ID: " + booking.getId(), headerFont);
        bookingId.setAlignment(Element.ALIGN_CENTER);
        doc.add(bookingId);
        doc.add(new Paragraph(" "));

        // Footer
        Paragraph footer = new Paragraph("Thank you for your booking!", textFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        doc.add(footer);

        doc.close();
        return output.toByteArray();
    }
}