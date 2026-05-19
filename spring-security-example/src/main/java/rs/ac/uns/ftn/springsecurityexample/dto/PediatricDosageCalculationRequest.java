package rs.ac.uns.ftn.springsecurityexample.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PediatricDosageCalculationRequest {

    @NotBlank(message = "Izbor preparata je obavezan.")
    private String productCode;

    @NotNull(message = "Uzrast u mesecima je obavezan.")
    private Integer ageMonths;

    @NotNull(message = "Težina deteta je obavezna.")
    @DecimalMin(value = "0.1", inclusive = true, message = "Težina mora biti veća od nule.")
    private BigDecimal weightKg;

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public Integer getAgeMonths() {
        return ageMonths;
    }

    public void setAgeMonths(Integer ageMonths) {
        this.ageMonths = ageMonths;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }
}
