package se.findersson.ateljenellie.service;

import org.springframework.stereotype.Service;
import se.findersson.ateljenellie.Poster;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PosterService {

    private final List<Poster> catalog = List.of(
            new Poster(1L, "Nellie i profil", new BigDecimal("199"),
                    "Ett närporträtt av Nellie i varmt ljus, med blicken riktad åt sidan.",
                    "40 × 30 cm", "Matt papper, 200 g/m²", "nellie-in-profile.jpg"),
            new Poster(2L, "Kvällsvila", new BigDecimal("249"),
                    "Nellie vilar med nosen i gräset medan solen går ner bakom henne.",
                    "60 × 45 cm", "Matt papper, 200 g/m²", "nellie-outside.jpg"),
            new Poster(3L, "Nellie kör agility", new BigDecimal("199"),
                    "Nellie kör agility på landet.",
                    "40 × 30 cm", "Matt papper, 200 g/m²", "nellie-agility.jpg")
    );

    public List<Poster> findAll() {
        return catalog;
    }
}