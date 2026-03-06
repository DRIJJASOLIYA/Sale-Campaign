package com.example.SaleCampaign.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "uk_campaign_product_campaign_product",
                columnNames = {"campaign_id", "product_id"}
        ),
        indexes = {
                @Index(name = "idx_campaign_product_campaign_id", columnList = "campaign_id"),
                @Index(name = "idx_campaign_product_product_id", columnList = "product_id")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CampaignProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_id", nullable = false)
    @JsonIgnore
    private CampaignModel campaign;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductModel product;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discount;
}
