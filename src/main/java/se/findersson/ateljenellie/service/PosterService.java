package se.findersson.ateljenellie.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import se.findersson.ateljenellie.model.Poster;
import se.findersson.ateljenellie.PosterEntity;
import se.findersson.ateljenellie.form.PosterForm;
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
        return save(form, null);
    }

    private Long save(PosterForm form, PosterEntity existing) throws IOException {
        Path target = null;
        String imageFile = existing == null ? null : existing.toPoster().imageFile();
        MultipartFile upload = form.getImage();

        try {
            if (existing == null || (upload != null && !upload.isEmpty())) {
                BufferedImage image = readImage(upload);
                Path directory = Files.createDirectories(Path.of("uploads", "images"));
                imageFile = UUID.randomUUID() + ".png";
                target = directory.resolve(imageFile);

                if (!ImageIO.write(image, "png", target.toFile())) {
                    throw new IOException("Kunde inte skriva PNG-filen.");
                }
            }

            PosterEntity poster = existing;
            if (poster == null) {
                poster = new PosterEntity(
                        form.getTitle(), form.getPrice(), form.getSalePrice(),
                        form.getDescription(), form.getSize(), form.getPaper(),
                        form.getStockQuantity(), imageFile
                );
            } else {
                poster.update(
                        form.getTitle(), form.getPrice(), form.getSalePrice(),
                        form.getDescription(), form.getSize(), form.getPaper(),
                        form.getStockQuantity(), imageFile
                );
            }

            return posterRepository.saveAndFlush(poster).getId();
        } catch (IOException | RuntimeException exception) {
            if (target != null) {
                try {
                    Files.deleteIfExists(target);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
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

    public List<Poster> findAll(String sort) {
        Sort order = switch (sort) {
            case "price-asc" -> Sort.by(Sort.Order.asc("price"), Sort.Order.asc("id"));
            case "price-desc" -> Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id"));
            case "newest" -> Sort.by(Sort.Direction.DESC, "id");
            default -> Sort.by("id");
        };

        return posterRepository.findAll(order).stream()
                .map(PosterEntity::toPoster)
                .toList();
    }

    public Optional<Poster> findById(long id) {
        return posterRepository.findById(id).map(PosterEntity::toPoster);
    }

    public Optional<PosterForm> findForm(long id) {
        return posterRepository.findById(id).map(entity -> {
            Poster poster = entity.toPoster();
            PosterForm form = new PosterForm();
            form.setTitle(poster.title());
            form.setPrice(poster.price());
            form.setDescription(poster.description());
            form.setSize(poster.size());
            form.setPaper(poster.paper());
            form.setSalePrice(entity.getSalePrice());
            form.setStockQuantity(entity.getStockQuantity());
            return form;
        });
    }

    public boolean update(long id, PosterForm form) throws IOException {
        Optional<PosterEntity> found = posterRepository.findById(id);
        if (found.isEmpty()) {
            return false;
        }

        save(form, found.get());
        return true;
    }
}