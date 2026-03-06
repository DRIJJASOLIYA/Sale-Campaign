package com.example.SaleCampaign.repository;

import com.example.SaleCampaign.entity.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<ProductModel,Long> {
    @Modifying(clearAutomatically = true)
    @Query(value = """
            UPDATE product_model p
            LEFT JOIN (
                SELECT cp.product_id AS product_id,
                       LEAST(MAX(cp.discount), 100) AS discount
                FROM campaign_product cp
                WHERE cp.campaign_id IN (:campaignIds)
                GROUP BY cp.product_id
            ) d ON d.product_id = p.id
            SET p.campaign_discount = COALESCE(d.discount, 0),
                p.current_price = ROUND(p.mrp * (100 - LEAST(COALESCE(p.discount, 0) + COALESCE(d.discount, 0), 100)) / 100, 2)
            """, nativeQuery = true)
    int applyCampaignDiscounts(@Param("campaignIds") List<Long> campaignIds);

    @Query(value = """
            SELECT DISTINCT p.id
            FROM product_model p
            LEFT JOIN campaign_product cp
              ON cp.product_id = p.id
              AND cp.campaign_id IN (:campaignIds)
            WHERE cp.campaign_id IS NOT NULL
               OR COALESCE(p.campaign_discount, 0) <> 0
            """, nativeQuery = true)
    List<Long> findProductIdsForCampaignRefresh(@Param("campaignIds") List<Long> campaignIds);
}
