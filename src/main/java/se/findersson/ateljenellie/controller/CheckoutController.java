package se.findersson.ateljenellie.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;
import se.findersson.ateljenellie.model.Poster;
import se.findersson.ateljenellie.service.PosterService;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CheckoutController {
    private final PosterService posterService;

    public CheckoutController(PosterService posterService) {
        this.posterService = posterService;
    }

    @PostMapping("/varukorg")
    public String addToCart(@RequestParam("posterId") long posterId, HttpSession session) {
        Poster poster = posterService.findById(posterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        cart(session).add(poster);
        return "redirect:/kassa";
    }

    @GetMapping("/kassa")
    public String checkout(HttpSession session, Model model) {
        List<CartLine> lines = cart(session).lines();
        BigDecimal total = lines.stream()
                .map(CartLine::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        return "checkout";
    }

    @PostMapping("/kassa/ta-bort")
    public String removePoster(@RequestParam("posterId") long posterId, HttpSession session) {
        cart(session).remove(posterId);
        return "redirect:/kassa";
    }

    @PostMapping("/kassa/slutfor")
    public String completeCheckout(HttpSession session, RedirectAttributes redirect) {
        if (cart(session).clear()) {
            redirect.addFlashAttribute("message", "Tack! Ditt testköp är klart.");
        }
        return "redirect:/kassa";
    }

    private Cart cart(HttpSession session) {
        synchronized (WebUtils.getSessionMutex(session)) {
            if (session.getAttribute("cart") instanceof Cart cart) {
                return cart;
            }

            Cart cart = new Cart();
            if (session.getAttribute("selectedPoster") instanceof Poster poster) {
                cart.add(poster);
                session.removeAttribute("selectedPoster");
            }
            session.setAttribute("cart", cart);
            return cart;
        }
    }

    public record CartLine(Poster poster, int quantity) {
        public BigDecimal subtotal() {
            return poster.price().multiply(BigDecimal.valueOf(quantity));
        }
    }

    private static class Cart {
        private final Map<Long, CartLine> items = new LinkedHashMap<>();

        synchronized void add(Poster poster) {
            items.merge(poster.id(), new CartLine(poster, 1),
                    (current, added) -> new CartLine(current.poster(), current.quantity() + 1));
        }

        synchronized List<CartLine> lines() {
            return List.copyOf(items.values());
        }

        synchronized void remove(long posterId) {
            items.remove(posterId);
        }

        synchronized boolean clear() {
            boolean hadItems = !items.isEmpty();
            items.clear();
            return hadItems;
        }
    }
}