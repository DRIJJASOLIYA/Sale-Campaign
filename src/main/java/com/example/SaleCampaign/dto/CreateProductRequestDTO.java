package com.example.SaleCampaign.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateProductRequestDTO {

    @NotBlank(message = "productName is required")
    private String productName;

    @NotNull(message = "mrp is required")
    @DecimalMin(value = "0.0", message = "mrp must be >= 0")
    private BigDecimal mrp;

    @NotNull(message = "discount is required")
    @DecimalMin(value = "0.0", message = "discount must be >= 0")
    @DecimalMax(value = "100.0", message = "discount must be <= 100")
    private BigDecimal discount;

    @NotNull(message = "inventory is required")
    @Min(value = 0, message = "inventory must be >= 0")
    private Integer inventory;

}
