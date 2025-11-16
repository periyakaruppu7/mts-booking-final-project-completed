package com.example.mts.booking.controller;

import com.example.mts.booking.entity.User;
import com.example.mts.booking.service.BookingService;
import com.example.mts.booking.service.MovieService;
import com.example.mts.booking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String homeRedirect() {
        return "redirect:/login";
    }

    @GetMapping("/home")
    public String home(@RequestParam(required = false) String keyword,
                      @AuthenticationPrincipal UserDetails userDetails,
                      Model model) {

        if (userDetails != null) {
            User user = userService.getUserByEmail(userDetails.getUsername());
            model.addAttribute("user", user);
        }

        try {
            if (keyword != null && !keyword.trim().isEmpty()) {
                model.addAttribute("movies", movieService.searchMovies(keyword.trim()));
                model.addAttribute("keyword", keyword.trim());
            } else {
                model.addAttribute("movies", movieService.getAllMovies());
            }
        } catch (Exception e) {
            model.addAttribute("error", "Failed to load movies: " + e.getMessage());
            model.addAttribute("movies", movieService.getAllMovies());
        }

        return "home";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        User user = userService.getUserByEmail(userDetails.getUsername());
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/update-profile")
    public String updateProfile(@RequestParam String name,
                              @RequestParam(required = false) String password,
                              @RequestParam(required = false) String confirmPassword,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        try {
            User user = userService.getUserByEmail(userDetails.getUsername());
            user.setName(name.trim());

            // Password update logic
            if (password != null && !password.trim().isEmpty()) {
                if (!password.equals(confirmPassword)) {
                    redirectAttributes.addFlashAttribute("error", "Passwords do not match");
                    return "redirect:/profile";
                }
                if (password.length() < 6) {
                    redirectAttributes.addFlashAttribute("error", "Password must be at least 6 characters long");
                    return "redirect:/profile";
                }
                user.setPassword(password); // Will be encoded in service
            }

            userService.saveUser(user);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
        }

        return "redirect:/profile";
    }

    @GetMapping("/booking-history")
    public String bookingHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        try {
            User user = userService.getUserByEmail(userDetails.getUsername());
            model.addAttribute("user", user);
            model.addAttribute("bookings", bookingService.getBookingsByUser(user.getId()));
        } catch (Exception e) {
            model.addAttribute("error", "Failed to load booking history: " + e.getMessage());
        }

        return "booking-history";
    }
}