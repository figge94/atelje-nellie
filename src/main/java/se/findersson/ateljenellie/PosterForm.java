package se.findersson.ateljenellie;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PosterForm {
    @NotBlank(message = "Ange en titel.")
    private String title;
    @NotNull(message = "Ange ett pris.")
    @DecimalMin(value = "0.01", message = "Priset måste vara minst 0,01 kr.")
    @Digits(integer = 6, fraction = 2, message = "Ange högst sex heltalssiffror och två decimaler.")
    private BigDecimal price;

    @NotBlank(message = "Ange bildens filnamn.")
    private String imageFile;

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

    public String getImageFile() {
        return imageFile;
    }

    public void setImageFile(String imageFile) {
        this.imageFile = imageFile;
    }
}