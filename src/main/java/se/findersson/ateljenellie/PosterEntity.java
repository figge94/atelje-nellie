package se.findersson.ateljenellie;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import se.findersson.ateljenellie.model.Poster;

import java.math.BigDecimal;

@Entity
@Table(name = "posters")
public class PosterEntity {
    public PosterEntity(String title, BigDecimal price, BigDecimal salePrice,
                        String description, String size, String paper,
                        int stockQuantity, String imageFile) {
        this.title = title;
        this.price = price;
        this.salePrice = salePrice;
        this.description = description;
        this.size = size;
        this.paper = paper;
        this.stockQuantity = stockQuantity;
        this.imageFile = imageFile;
    }

    public Long getId() {
        return id;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(precision = 8, scale = 2)
    private BigDecimal salePrice;

    private String description;
    private String size;
    private String paper;

    @Column(nullable = false)
    private int stockQuantity = 0;

    @Column(nullable = false)
    private String imageFile;

    protected PosterEntity() {
    }

    public Poster toPoster() {
        return new Poster(id, title, price, description, size, paper, imageFile);
    }

    public void update(String title, BigDecimal price, BigDecimal salePrice,
                       String description, String size, String paper,
                       int stockQuantity, String imageFile) {
        this.title = title;
        this.price = price;
        this.salePrice = salePrice;
        this.description = description;
        this.size = size;
        this.paper = paper;
        this.stockQuantity = stockQuantity;
        this.imageFile = imageFile;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }
}