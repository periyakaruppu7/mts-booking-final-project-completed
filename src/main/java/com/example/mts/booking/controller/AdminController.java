package com.example.mts.booking.controller;

import com.example.mts.booking.entity.Movie;
import com.example.mts.booking.entity.ShowTime;
import com.example.mts.booking.entity.Theater;
import com.example.mts.booking.entity.User;
import com.example.mts.booking.service.MovieService;
import com.example.mts.booking.service.ShowTimeService;
import com.example.mts.booking.service.TheaterService;
import com.example.mts.booking.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final MovieService movieService;
    private final TheaterService theaterService;
    private final ShowTimeService showTimeService;
    private final UserService userService;

    public AdminController(MovieService movieService,
                           TheaterService theaterService,
                           ShowTimeService showTimeService,
                           UserService userService) {
        this.movieService = movieService;
        this.theaterService = theaterService;
        this.showTimeService = showTimeService;
        this.userService = userService;
    }

    /* ---------------------------
       Helper: check admin authority
       --------------------------- */
    private boolean isAdmin(Collection<? extends GrantedAuthority> authorities) {
        if (authorities == null) return false;
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals("ROLE_ADMIN") || a.equals("ADMIN"));
    }

    private User getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) return null;
        return userService.getUserByEmail(userDetails.getUsername());
    }

    /* ====================
       DASHBOARD
       ==================== */
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            User user = getCurrentUser(userDetails);
            List<Movie> movies = movieService.getAllMovies();
            List<Theater> theaters = theaterService.getAllTheaters();
            List<ShowTime> showtimes = showTimeService.getAllShowTimes();

            model.addAttribute("user", user);
            model.addAttribute("movies", movies);
            model.addAttribute("theaters", theaters);
            model.addAttribute("showtimes", showtimes);
            model.addAttribute("today", LocalDate.now());
            return "admin-dashboard";
        } catch (Exception e) {
            log.error("Error loading admin dashboard", e);
            ra.addFlashAttribute("error", "Failed to load dashboard");
            return "redirect:/";
        }
    }

    /* ====================
       MOVIES
       ==================== */
    @GetMapping("/movies")
    public String movies(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        model.addAttribute("user", getCurrentUser(userDetails));
        model.addAttribute("movies", movieService.getAllMovies());
        return "admin-movies";
    }

    @GetMapping("/movies/new")
    public String newMovie(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }
        model.addAttribute("user", getCurrentUser(userDetails));
        model.addAttribute("movie", new Movie());
        return "create-movie";
    }

    @PostMapping("/movies")
    public String createMovie(@AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam String title,
                              @RequestParam String genre,
                              @RequestParam String description,
                              @RequestParam String posterUrl,
                              @RequestParam(required = false) String trailerUrl,
                              RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Movie m = new Movie();
            m.setTitle(title);
            m.setGenre(genre);
            m.setDescription(description);
            m.setPosterUrl(posterUrl);
            m.setTrailerUrl(trailerUrl == null ? "" : trailerUrl);
            movieService.saveMovie(m);
            ra.addFlashAttribute("success", "Movie added: " + m.getTitle());
        } catch (Exception e) {
            log.error("Failed to add movie", e);
            ra.addFlashAttribute("error", "Failed to add movie: " + e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @GetMapping("/movies/edit/{id}")
    public String editMovieForm(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                Model model, RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Movie movie = movieService.getMovieById(id);
            model.addAttribute("user", getCurrentUser(userDetails));
            model.addAttribute("movie", movie);
            return "edit-movie";
        } catch (Exception e) {
            log.error("Error loading movie edit form for id {}", id, e);
            ra.addFlashAttribute("error", "Movie not found");
            return "redirect:/admin/movies";
        }
    }

    @PostMapping("/movies/update/{id}")
    public String updateMovie(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              @RequestParam String title,
                              @RequestParam String genre,
                              @RequestParam String description,
                              @RequestParam String posterUrl,
                              @RequestParam(required = false) String trailerUrl,
                              RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Movie movie = movieService.getMovieById(id);
            movie.setTitle(title);
            movie.setGenre(genre);
            movie.setDescription(description);
            movie.setPosterUrl(posterUrl);
            movie.setTrailerUrl(trailerUrl == null ? "" : trailerUrl);
            movieService.saveMovie(movie);
            ra.addFlashAttribute("success", "Movie updated: " + movie.getTitle());
        } catch (Exception e) {
            log.error("Failed to update movie id {}", id, e);
            ra.addFlashAttribute("error", "Failed to update movie: " + e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    @PostMapping("/movies/delete/{id}")
    public String deleteMovie(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Movie movie = movieService.getMovieById(id);
            movieService.deleteMovie(id);
            ra.addFlashAttribute("success", "Movie deleted: " + movie.getTitle());
        } catch (Exception e) {
            log.error("Failed to delete movie id {}", id, e);
            ra.addFlashAttribute("error", "Failed to delete movie: " + e.getMessage());
        }
        return "redirect:/admin/movies";
    }

    /* ====================
       THEATERS
       ==================== */
    @GetMapping("/theaters")
    public String theaters(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }
        model.addAttribute("user", getCurrentUser(userDetails));
        model.addAttribute("theaters", theaterService.getAllTheaters());
        return "admin-theaters";
    }

    @GetMapping("/theaters/new")
    public String newTheater(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }
        model.addAttribute("user", getCurrentUser(userDetails));
        model.addAttribute("theater", new Theater());
        return "create-theater";
    }

    @PostMapping("/theaters")
    public String createTheater(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String name,
                                @RequestParam String location,
                                RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Theater t = new Theater();
            t.setName(name);
            t.setLocation(location);
            theaterService.saveTheater(t);
            ra.addFlashAttribute("success", "Theater added: " + t.getName());
        } catch (Exception e) {
            log.error("Failed to add theater", e);
            ra.addFlashAttribute("error", "Failed to add theater: " + e.getMessage());
        }
        return "redirect:/admin/theaters";
    }

    @PostMapping("/theaters/update/{id}")
    public String updateTheater(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String name,
                                @RequestParam String location,
                                RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Theater t = theaterService.getTheaterById(id);
            t.setName(name);
            t.setLocation(location);
            theaterService.saveTheater(t);
            ra.addFlashAttribute("success", "Theater updated: " + t.getName());
        } catch (Exception e) {
            log.error("Failed to update theater id {}", id, e);
            ra.addFlashAttribute("error", "Failed to update theater: " + e.getMessage());
        }
        return "redirect:/admin/theaters";
    }

    @PostMapping("/theaters/delete/{id}")
    public String deleteTheater(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Theater th = theaterService.getTheaterById(id);
            theaterService.deleteTheater(id);
            ra.addFlashAttribute("success", "Theater deleted: " + th.getName());
        } catch (Exception e) {
            log.error("Failed to delete theater id {}", id, e);
            ra.addFlashAttribute("error", "Failed to delete theater: " + e.getMessage());
        }
        return "redirect:/admin/theaters";
    }

    /* ====================
       SHOWTIMES
       ==================== */
    @GetMapping("/showtimes")
    public String showtimes(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        model.addAttribute("user", getCurrentUser(userDetails));
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("theaters", theaterService.getAllTheaters());
        model.addAttribute("showtimes", showTimeService.getAllShowTimes());
        model.addAttribute("today", LocalDate.now());
        return "admin-showtimes";
    }

    @GetMapping("/showtimes/new")
    public String newShowtime(@AuthenticationPrincipal UserDetails userDetails, Model model, RedirectAttributes ra) {
        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        model.addAttribute("user", getCurrentUser(userDetails));
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("theaters", theaterService.getAllTheaters());
        model.addAttribute("showtime", new ShowTime());
        model.addAttribute("today", LocalDate.now());
        return "create-showtime";
    }

    @PostMapping("/showtimes")
    public String createShowtime(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam Long movieId,
                                 @RequestParam Long theaterId,
                                 @RequestParam String date,
                                 @RequestParam String time,
                                 @RequestParam(defaultValue = "100") Integer availableSeats,
                                 @RequestParam(defaultValue = "12.99") Double price,
                                 RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            Movie movie = movieService.getMovieById(movieId);
            Theater theater = theaterService.getTheaterById(theaterId);

            ShowTime st = new ShowTime();
            st.setMovie(movie);
            st.setTheater(theater);
            st.setDate(LocalDate.parse(date));
            st.setTime(time);
            st.setAvailableSeats(availableSeats);
            st.setPrice(price);

            showTimeService.saveShowTime(st);
            ra.addFlashAttribute("success", "Showtime added for: " + movie.getTitle());
        } catch (Exception e) {
            log.error("Failed to add showtime", e);
            ra.addFlashAttribute("error", "Failed to add showtime: " + e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/showtimes/update/{id}")
    public String updateShowtime(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam Long movieId,
                                 @RequestParam Long theaterId,
                                 @RequestParam String date,
                                 @RequestParam String time,
                                 @RequestParam Integer availableSeats,
                                 @RequestParam Double price,
                                 RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            ShowTime existing = showTimeService.getShowTimeById(id);
            Movie movie = movieService.getMovieById(movieId);
            Theater theater = theaterService.getTheaterById(theaterId);

            existing.setMovie(movie);
            existing.setTheater(theater);
            existing.setDate(LocalDate.parse(date));
            existing.setTime(time);
            existing.setAvailableSeats(availableSeats);
            existing.setPrice(price);

            showTimeService.saveShowTime(existing);
            ra.addFlashAttribute("success", "Showtime updated");
        } catch (Exception e) {
            log.error("Failed to update showtime id {}", id, e);
            ra.addFlashAttribute("error", "Failed to update showtime: " + e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/showtimes/delete/{id}")
    public String deleteShowtime(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes ra) {

        if (!isAdmin(userDetails == null ? null : userDetails.getAuthorities())) {
            ra.addFlashAttribute("error", "Access denied");
            return "redirect:/login";
        }

        try {
            ShowTime st = showTimeService.getShowTimeById(id);
            showTimeService.deleteShowTime(id);
            ra.addFlashAttribute("success", "Showtime deleted for: " + st.getMovie().getTitle());
        } catch (Exception e) {
            log.error("Failed to delete showtime id {}", id, e);
            ra.addFlashAttribute("error", "Failed to delete showtime: " + e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }
}
