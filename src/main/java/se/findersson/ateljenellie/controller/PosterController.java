package se.findersson.ateljenellie.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import se.findersson.ateljenellie.model.Poster;
import se.findersson.ateljenellie.form.PosterForm;
import se.findersson.ateljenellie.service.PosterService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
public class PosterController {

    private final PosterService posterService;

    public PosterController(PosterService posterService) {
        this.posterService = posterService;
    }

    @GetMapping("/posters")
    public String posters(
            @RequestParam(name = "sort", defaultValue = "oldest") String sort,
            Model model) {
        model.addAttribute("posters", posterService.findAll(sort));
        model.addAttribute("sort", sort);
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
            RedirectAttributes redirectAttributes) {

        validateSalePrice(form, result);

        if (result.hasErrors()) {
            return "poster-form";
        }

        Long id;
        try {
            id = posterService.create(form);
        } catch (IllegalArgumentException exception) {
            result.rejectValue("image", "image.invalid", exception.getMessage());
            return "poster-form";
        } catch (IOException exception) {
            result.rejectValue("image", "image.uploadFailed",
                    "Bilden kunde inte läsas eller sparas.");
            return "poster-form";
        }

        redirectAttributes.addFlashAttribute("savedMessage", "Postern sparades med id " + id + ".");
        return "redirect:/posters/new";
    }

    @GetMapping("/posters/{id}/edit")
    public String editPoster(@PathVariable("id") long id, Model model) {
        PosterForm form = posterService.findForm(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("posterForm", form);
        model.addAttribute("editId", id);
        return "poster-form";
    }

    @PostMapping("/posters/{id}/edit")
    public String updatePoster(
            @PathVariable("id") long id,
            @Valid @ModelAttribute("posterForm") PosterForm form,
            BindingResult result,
            Model model) {

        model.addAttribute("editId", id);
        validateSalePrice(form, result);

        if (result.hasErrors()) {
            return "poster-form";
        }

        try {
            if (!posterService.update(id, form)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException exception) {
            result.rejectValue("image", "image.invalid", exception.getMessage());
            return "poster-form";
        } catch (IOException exception) {
            result.rejectValue("image", "image.uploadFailed",
                    "Bilden kunde inte läsas eller sparas.");
            return "poster-form";
        }

        return "redirect:/posters/" + id;
    }

    private void validateSalePrice(PosterForm form, BindingResult result) {
        if (form.getSalePrice() != null && form.getPrice() != null
                && form.getSalePrice().compareTo(form.getPrice()) >= 0) {
            result.rejectValue("salePrice", "salePrice.tooHigh",
                    "Reapriset måste vara lägre än ordinarie pris.");
        }
    }

    private Poster findPoster(long posterId) {
        return posterService.findById(posterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}