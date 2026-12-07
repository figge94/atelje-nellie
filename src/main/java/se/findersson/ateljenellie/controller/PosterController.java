package se.findersson.ateljenellie.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import se.findersson.ateljenellie.Poster;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PosterController {

    private final List<Poster> catalog = List.of(
            new Poster(1L, "Nellie i profil", new BigDecimal("199"),
                    "Ett närporträtt av Nellie i varmt ljus, med blicken riktad åt sidan.",
                    "40 × 30 cm", "Matt papper, 200 g/m²", "nellie-in-profile.jpg"),
            new Poster(2L, "Kvällsvila", new BigDecimal("249"),
                    "Nellie vilar med nosen i gräset medan solen går ner bakom henne.",
                    "60 × 45 cm", "Matt papper, 200 g/m²", "nellie-outside.jpg")
    );

    @GetMapping("/posters")
    public String posters(Model model) {
        model.addAttribute("posters", catalog);
        return "posters";
    }

    @GetMapping("/posters/{id}")
    public String posterDetails(@PathVariable("id") long id, Model model) {
        model.addAttribute("poster", findPoster(id));
        return "poster-details";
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