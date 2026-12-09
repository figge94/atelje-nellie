package se.findersson.ateljenellie.model;

import java.math.BigDecimal;

public record Poster(
        long id,
        String title,
        BigDecimal price,
        String description,
        String size,
        String paper,
        String imageFile
) {
}