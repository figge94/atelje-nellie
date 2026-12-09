package se.findersson.ateljenellie.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import se.findersson.ateljenellie.Poster;
import se.findersson.ateljenellie.PosterEntity;
import se.findersson.ateljenellie.PosterForm;
import se.findersson.ateljenellie.repository.PosterRepository;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PosterService {

    private final PosterRepository posterRepository;

    public PosterService(PosterRepository posterRepository) {
        this.posterRepository = posterRepository;
    }

    public Long create(PosterForm form) throws IOException {
        BufferedImage image = readImage(form.getImage());
        Path directory = Files.createDirectories(Path.of("uploads", "images"));
        String imageFile = UUID.randomUUID() + ".png";
        Path target = directory.resolve(imageFile);

        PosterEntity poster = new PosterEntity(
                form.getTitle(),
                form.getPrice(),
                form.getSalePrice(),
                form.getDescription(),
                form.getSize(),
                form.getPaper(),
                form.getStockQuantity(),
                imageFile
        );

        try {
            if (!ImageIO.write(image, "png", target.toFile())) {
                throw new IOException("Kunde inte skriva PNG-filen.");
            }
            return posterRepository.saveAndFlush(poster).getId();
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    private BufferedImage readImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Välj en bild.");
        }

        try (var input = file.getInputStream();
             var imageInput = ImageIO.createImageInputStream(input)) {
            var readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Välj en JPEG- eller PNG-bild.");
            }

            var reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("JPEG") && !format.equalsIgnoreCase("PNG")) {
                    throw new IllegalArgumentException("Välj en JPEG- eller PNG-bild.");
                }

                reader.setInput(imageInput);
                if (reader.getWidth(0) > 4000 || reader.getHeight(0) > 4000) {
                    throw new IllegalArgumentException("Bilden får vara högst 4000 × 4000 pixlar.");
                }

                return reader.read(0);
            } finally {
                reader.dispose();
            }
        }
    }

    public List<Poster> findAll() {
        return posterRepository.findAll(Sort.by("id")).stream()
                .map(PosterEntity::toPoster)
                .toList();
    }

    public Optional<Poster> findById(long id) {
        return posterRepository.findById(id).map(PosterEntity::toPoster);
    }
}