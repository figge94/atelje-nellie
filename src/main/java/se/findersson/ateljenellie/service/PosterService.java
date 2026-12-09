package se.findersson.ateljenellie.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import se.findersson.ateljenellie.Poster;
import se.findersson.ateljenellie.PosterEntity;
import se.findersson.ateljenellie.PosterForm;
import se.findersson.ateljenellie.repository.PosterRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class PosterService {

    private final PosterRepository posterRepository;

    public PosterService(PosterRepository posterRepository) {
        this.posterRepository = posterRepository;
    }

    public Long create(PosterForm form) {
        PosterEntity poster = new PosterEntity(
                form.getTitle(),
                form.getPrice(),
                form.getSalePrice(),
                form.getDescription(),
                form.getSize(),
                form.getPaper(),
                form.getStockQuantity(),
                form.getImageFile()
        );

        return posterRepository.save(poster).getId();
    }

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
        return posterRepository.findAll(Sort.by("id")).stream()
                .map(PosterEntity::toPoster)
                .toList();
    }

    public Optional<Poster> findById(long id) {
        return posterRepository.findById(id).map(PosterEntity::toPoster);
    }
}