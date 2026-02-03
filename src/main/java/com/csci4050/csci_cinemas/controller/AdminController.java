package com.csci4050.csci_cinemas.controller;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.model.data.embeddable.MovieGenre;
import com.csci4050.csci_cinemas.model.data.embeddable.MpaaRating;
import com.csci4050.csci_cinemas.model.data.entity.Auditorium;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.model.data.entity.User;
import com.csci4050.csci_cinemas.model.util.CinemaStats;
import com.csci4050.csci_cinemas.repository.AuditoriumRepository;
import com.csci4050.csci_cinemas.repository.UserRepository;
import com.csci4050.csci_cinemas.service.StatsService;
import com.csci4050.csci_cinemas.service.UserService;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Admin-related webpage requests controller
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final UserService userService;
    private final AuditoriumRepository auditoriumRepository;
    private final StatsService statsService;

    public AdminController(
            UserRepository userRepository,
            UserService userService,
            AuditoriumRepository auditoriumRepository,
            StatsService statsService) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.auditoriumRepository = auditoriumRepository;
        this.statsService = statsService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(
            Model model,
            @RequestParam(required = false) String userQuery,
            @RequestParam(required = false) String view,
            @RequestParam(required = false) Long selectedUserId,
            @RequestParam(required = false) Boolean deletionSuccessful
    ) {
        List<User> users;
        Movie movie = new Movie();
        movie.setMinutesOfRuntime(1);

        if (userQuery != null && !userQuery.isEmpty()) {
            users = userService.search(userQuery);
            model.addAttribute("userQuery", userQuery);
        } else {
            users = userRepository.findAllUnarchived();
        }

        if (selectedUserId != null) {
            Optional<User> selectedUser = userRepository.findById(selectedUserId);
            selectedUser.ifPresent(user -> model.addAttribute("selectedUser", user));
        }

        if (ArgAssessor.isBlank(view)) {
            view = "users";
        }

        if (deletionSuccessful != null && deletionSuccessful) {
            model.addAttribute("deletionSuccessful", true);
        }

        CinemaStats cinemaStats = statsService.getCinemaStats();
        Auditorium newAuditorium = new Auditorium();
        newAuditorium.setName("Auditorium " + (auditoriumRepository.countAllUnarchived() + 1));

        model.addAttribute("newMovie", movie);
        model.addAttribute("newAuditorium", newAuditorium);
        model.addAttribute("cinemaStats", cinemaStats);
        model.addAttribute("view", view);
        model.addAttribute("users", users);
        model.addAttribute("mpaaRatings", MpaaRating.getNames());
        model.addAttribute("movieGenres", MovieGenre.getNames());
        model.addAttribute("auditoriums", auditoriumRepository.findAllUnarchived());

        return "web/admin/admin-dashboard";
    }
}
