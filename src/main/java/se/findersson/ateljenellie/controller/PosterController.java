package se.findersson.ateljenellie.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import se.findersson.ateljenellie.Poster;
import se.findersson.ateljenellie.PosterForm;
import se.findersson.ateljenellie.service.PosterService;

@Controller
public class PosterController {

    private final PosterService posterService;

    public PosterController(PosterService posterService) {
        this.posterService = posterService;
    }

    @GetMapping("/posters")
    public String posters(Model model) {
        model.addAttribute("posters", posterService.findAll());
        return "posters";
    }

    @GetMapping("/posters/{id}")
    public String posterDetails(@PathVariable("id") long id, Model model) {
        model.addAttribute("poster", findPoster(id));
        return "poster-details";
    }

    @GetMapping("/posters/new")
    public String newPoster(Model model) {
        model.addAttribute("posterForm", new PosterForm());
        return "poster-form";
    }

    @PostMapping("/posters")
    public String createPoster(
            @Valid @ModelAttribute("posterForm") PosterForm form,
            BindingResult result,
            Model model) {
        if (result.hasErrors()) {
            return "poster-form";
        }

        model.addAttribute("validTitle", true);
        return "poster-form";
    }

    @PostMapping("/varukorg")
    public String addToCart(@RequestParam("posterId") long posterId, HttpSession session) {
        Poster selectedPoster = findPoster(posterId);
        session.setAttribute("selectedPoster", selectedPoster);
        return "redirect:/kassa";
    }

    private Poster findPoster(long posterId) {
        return posterService.findAll().stream()
                .filter(poster -> poster.id() == posterId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}