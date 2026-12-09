package se.findersson.ateljenellie.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.findersson.ateljenellie.PosterEntity;

public interface PosterRepository extends JpaRepository<PosterEntity, Long> {
}