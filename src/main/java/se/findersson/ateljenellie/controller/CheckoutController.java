package se.findersson.ateljenellie.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import se.findersson.ateljenellie.Poster;

@Controller
public class CheckoutController {

    @GetMapping("/kassa")
    public String checkout(
            @SessionAttribute(name = "selectedPoster", required = false) Poster poster,
            Model model) {
        model.addAttribute("selectedPoster", poster);
        return "checkout";
    }

    @PostMapping("/kassa/ta-bort")
    public String removePoster(HttpSession session) {
        session.removeAttribute("selectedPoster");
        return "redirect:/kassa";
    }

    @PostMapping("/kassa/slutfor")
    public String completeCheckout(HttpSession session, RedirectAttributes redirect) {
        if (session.getAttribute("selectedPoster") != null) {
            session.removeAttribute("selectedPoster");
            redirect.addFlashAttribute("message", "Tack! Ditt testköp är klart.");
        }
        return "redirect:/kassa";
    }
}