package se.findersson.ateljenellie;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PosterController {

    @GetMapping("/posters")
    public String posters() {
        return "Välkommen till Ateljé Nellie!";
    }
}