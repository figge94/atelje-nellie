package se.findersson.ateljenellie.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public class PosterForm {
    @NotBlank(message = "Ange en titel.")
    private String title;

    @NotNull(message = "Ange ett pris.")
    @DecimalMin(value = "0.01", message = "Priset måste vara minst 0,01 kr.")
    @Digits(integer = 6, fraction = 2,
            message = "Ange högst sex heltalssiffror och två decimaler.")
    private BigDecimal price;

    @DecimalMin(value = "0.01", message = "Reapriset måste vara minst 0,01 kr.")
    @Digits(integer = 6, fraction = 2)
    private BigDecimal salePrice;

    private String description;
    private String size;
    private String paper;

    @NotNull(message = "Ange antal i lager.")
    @PositiveOrZero(message = "Antal i lager får inte vara negativt.")
    private Integer stockQuantity;

    private MultipartFile image;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getPaper() {
        return paper;
    }

    public void setPaper(String paper) {
        this.paper = paper;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public MultipartFile getImage() {
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }
}