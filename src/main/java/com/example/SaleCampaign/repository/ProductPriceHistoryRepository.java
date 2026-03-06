package com.example.SaleCampaign.repository;

import com.example.SaleCampaign.entity.ProductPriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPriceHistoryRepository extends JpaRepository<ProductPriceHistory, Long> {


    Page<ProductPriceHistory> findByProductIdOrderByChangedAtDesc(Long productId, Pageable pageable);

    @Query(value = """
            SELECT h.*
            FROM product_price_history h
            JOIN (
                SELECT product_id, MAX(changed_at) AS max_changed
                FROM product_price_history
                WHERE product_id IN (:productIds)
                GROUP BY product_id
            ) t ON h.product_id = t.product_id AND h.changed_at = t.max_changed
            """, nativeQuery = true)
    List<ProductPriceHistory> findLatestByProductIds(@Param("productIds") List<Long> productIds);
}
