package com.csci4050.csci_cinemas.controller;

import com.csci4050.csci_cinemas.component.util.ArgAssessor;
import com.csci4050.csci_cinemas.model.data.entity.Movie;
import com.csci4050.csci_cinemas.repository.MovieRepository;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Random;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles homepage webpage requests
 */
@Controller
public class MainController implements ErrorController {
    private static int errorMsgNum = 0;
    private final MovieRepository movieRepository;

    /**
     * Injection-ready {@code MainController} constructor.
     */
    public MainController(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        List<Movie> nowPlaying = movieRepository.findNowPlaying();
        model.addAttribute("now_playing", nowPlaying);
        List<Movie> comingSoon = movieRepository.findComingSoon();
        model.addAttribute("coming_soon", comingSoon);
        return "web/index";
    }

    @RequestMapping("/error")
    public String error(HttpServletRequest request, Model model, @RequestParam(required = false) String errorMessage) {
        String[] genericMessages = {
            "You shouldn't be here, an error has occurred!",
            "Better get the popcorn, something interesting's going on here...",
            "Our devs are checking behind-the-scenes.",
            "A D-List actor's playing the role of our server today.",
            "We ran out of movie magic.",
            "Your Functional Site Subscription has expired!"
        };
        Random generator = new Random();
        int randomMessageNum = generator.nextInt(genericMessages.length);
        String message = genericMessages[randomMessageNum];

        if (ArgAssessor.isValue(errorMessage)) {
            message = errorMessage;
        } else if (ArgAssessor.isValue((String)request.getAttribute(RequestDispatcher.ERROR_MESSAGE))) {
            message = (String)request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
            model.addAttribute("errorCode", request.getAttribute(RequestDispatcher.ERROR_MESSAGE));
        }

        model.addAttribute("errorMessage", message);
        return "web/error";
    }
}
