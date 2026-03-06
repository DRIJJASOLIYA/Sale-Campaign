package com.example.SaleCampaign.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductPriceHistoryResponseDTO {
    private Long id;
    private BigDecimal mrp;
    private BigDecimal discount;
    private BigDecimal currentPrice;
    private LocalDateTime changedAt;
}
