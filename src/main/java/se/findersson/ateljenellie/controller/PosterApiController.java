package se.findersson.ateljenellie.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.findersson.ateljenellie.model.Poster;
import se.findersson.ateljenellie.service.PosterService;

import java.util.List;

@RestController
@RequestMapping("/api/posters")
public class PosterApiController {
    private final PosterService posterService;

    public PosterApiController(PosterService posterService) {
        this.posterService = posterService;
    }

    @GetMapping
    public List<Poster> findAll() {
        return posterService.findAll("oldest");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Poster> findById(@PathVariable("id") long id) {
        return ResponseEntity.of(posterService.findById(id));
    }
}