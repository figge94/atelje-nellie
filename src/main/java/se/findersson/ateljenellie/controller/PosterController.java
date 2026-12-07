package se.findersson.ateljenellie.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import se.findersson.ateljenellie.Poster;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PosterController {

    private final List<Poster> catalog = List.of(
            new Poster(1L, "Soffchefen", new BigDecimal("199")),
            new Poster(2L, "Skogspatrullen", new BigDecimal("249"))
    );

    @GetMapping("/posters")
    public String posters(Model model) {
        model.addAttribute("posters", catalog);
        return "posters";
    }

    @PostMapping("/varukorg")
    public String addToCart(@RequestParam("posterId") long posterId, HttpSession session) {
        Poster selectedPoster = findPoster(posterId);
        session.setAttribute("selectedPoster", selectedPoster);
        return "redirect:/kassa";
    }

    private Poster findPoster(long posterId) {
        return catalog.stream()
                .filter(poster -> poster.id() == posterId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}