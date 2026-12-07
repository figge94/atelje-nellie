package se.findersson.ateljenellie;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PosterController {

    @GetMapping("/posters")
    public String posters(Model model) {
        model.addAttribute("posters", List.of(
                new Poster("Soffchefen", new BigDecimal("199")),
                new Poster("Skogspatrullen", new BigDecimal("249"))
        ));
        return "posters";
    }
}