package com.example.SaleCampaign.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CampaignDiscountResponseDTO {
    private Long productId;
    private BigDecimal discount;
}
