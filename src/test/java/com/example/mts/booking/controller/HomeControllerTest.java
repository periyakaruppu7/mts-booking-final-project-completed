package com.example.mts.booking.controller;

import com.example.mts.booking.entity.User;
import com.example.mts.booking.service.BookingService;
import com.example.mts.booking.service.MovieService;
import com.example.mts.booking.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HomeController.class)
@AutoConfigureMockMvc(addFilters = false)   // ← CRITICAL: disables security filters
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private MovieService movieService;
    @MockBean private BookingService bookingService;
    @MockBean private UserService userService;

    private User mockUser() {
        User u = new User();
        u.setId(1L);
        u.setEmail("test@example.com");
        u.setName("Test User");
        return u;
    }

    // ROOT REDIRECT
    @Test
    void testRoot_NotLoggedIn() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(redirectedUrl("/login"));
    }

    // HOME PAGE
    @Test
    @WithMockUser(username = "test@example.com", roles = {"USER"})
    void testHome_User() throws Exception {

        when(userService.getUserByEmail("test@example.com")).thenReturn(mockUser());
        when(movieService.getAllMovies()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("movies"))
                .andExpect(model().attributeExists("user"));
    }

    // SEARCH MOVIES
    @Test
    @WithMockUser(username = "test@example.com", roles = {"USER"})
    void testSearchMovies_User() throws Exception {

        when(userService.getUserByEmail("test@example.com")).thenReturn(mockUser());
        when(movieService.searchMovies(anyString())).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/home").param("keyword", "leo"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("movies"))
                .andExpect(model().attributeExists("user"));
    }

    // PROFILE
    @Test
    @WithMockUser(username = "test@example.com", roles = {"USER"})
    void testProfile_User() throws Exception {

        when(userService.getUserByEmail("test@example.com")).thenReturn(mockUser());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeExists("user"));
    }

    // UPDATE PROFILE
    @Test
    @WithMockUser(username = "test@example.com", roles = {"USER"})
    void testUpdateProfile_User() throws Exception {

        when(userService.getUserByEmail("test@example.com")).thenReturn(mockUser());

        mockMvc.perform(post("/update-profile")
                .param("name", "NewUser")
                .param("password", "")
                .param("confirmPassword", ""))
                .andExpect(redirectedUrl("/profile"));
    }

    // BOOKING HISTORY
    @Test
    @WithMockUser(username = "test@example.com", roles = {"USER"})
    void testBookingHistory_User() throws Exception {

        when(userService.getUserByEmail("test@example.com")).thenReturn(mockUser());
        when(bookingService.getBookingsByUser(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/booking-history"))
                .andExpect(status().isOk())
                .andExpect(view().name("booking-history"))
                .andExpect(model().attributeExists("bookings"))
                .andExpect(model().attributeExists("user"));
    }
}
