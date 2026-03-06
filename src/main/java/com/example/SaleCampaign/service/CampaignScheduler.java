package com.example.SaleCampaign.service;

import com.example.SaleCampaign.entity.CampaignModel;
import com.example.SaleCampaign.entity.ProductModel;
import com.example.SaleCampaign.entity.ProductPriceHistory;
import com.example.SaleCampaign.repository.CampaignRepository;
import com.example.SaleCampaign.repository.ProductPriceHistoryRepository;
import com.example.SaleCampaign.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CampaignScheduler {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Autowired
    CampaignRepository campaignRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    ProductPriceHistoryRepository productPriceHistoryRepository;


    // Runs every 5 minutes (you can change to daily if you want)
    @Scheduled(cron = "0 */5 * * * ?")
    @Transactional
    public void refreshDiscounts() {

        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        List<CampaignModel> campaigns = campaignRepository.findAll();
        for (CampaignModel campaign : campaigns) {
            LocalDate start = campaign.getStartDate().toLocalDate();
            LocalDate end = campaign.getEndDate().toLocalDate();
            String status;
            if (end.isBefore(today)) {
                status = "ENDED";
            } else if (!today.isBefore(start) && !today.isAfter(end)) {
                status = "ACTIVE";
            } else {
                status = "SCHEDULED";
            }
            campaign.setStatus(status);
        }
        campaignRepository.saveAll(campaigns);

        List<Long> activeCampaignIds = campaignRepository
                .findByStartDateLessThanEqualAndEndDateGreaterThanEqual(now, now)
                .stream()
                .map(CampaignModel::getId)
                .toList();

        List<Long> idsForQuery = activeCampaignIds.isEmpty()
                ? List.of(-1L)
                : activeCampaignIds;

        List<Long> affectedProductIds = productRepository.findProductIdsForCampaignRefresh(idsForQuery);
        if (activeCampaignIds.isEmpty() && affectedProductIds.isEmpty()) {
            return;
        }

        productRepository.applyCampaignDiscounts(idsForQuery);

        if (affectedProductIds.isEmpty()) {
            return;
        }

        List<ProductModel> affectedProducts = productRepository.findAllById(affectedProductIds);
        Map<Long, ProductPriceHistory> latestHistoryByProductId = productPriceHistoryRepository
                .findLatestByProductIds(affectedProductIds)
                .stream()
                .collect(Collectors.toMap(
                        h -> h.getProduct().getId(),
                        Function.identity(),
                        this::pickLatestHistory
                ));

        LocalDateTime changedAt = LocalDateTime.now();
        List<ProductPriceHistory> historyList = affectedProducts.stream()
                .map(product -> {
                    ProductPriceHistory history = new ProductPriceHistory();
                    history.setProduct(product);
                    history.setMrp(product.getMrp());
                    history.setDiscount(getTotalDiscount(product));
                    history.setCurrentPrice(product.getCurrentPrice());
                    history.setChangedAt(changedAt);
                    return history;
                })
                .filter(history -> shouldRecord(history, latestHistoryByProductId.get(history.getProduct().getId())))
                .toList();

        if (historyList.isEmpty()) {
            return;
        }

        productPriceHistoryRepository.saveAll(historyList);
    }

    private BigDecimal getTotalDiscount(ProductModel product) {
        BigDecimal base = product.getBaseDiscount() == null ? BigDecimal.ZERO : product.getBaseDiscount();
        BigDecimal campaign = product.getCampaignDiscount() == null ? BigDecimal.ZERO : product.getCampaignDiscount();
        BigDecimal total = base.add(campaign);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (total.compareTo(HUNDRED) > 0) {
            return HUNDRED;
        }
        return total;
    }

    private boolean shouldRecord(ProductPriceHistory current, ProductPriceHistory last) {
        if (last == null) {
            return true;
        }
        return compareBigDecimal(current.getMrp(), last.getMrp()) != 0
                || compareBigDecimal(current.getDiscount(), last.getDiscount()) != 0
                || compareBigDecimal(current.getCurrentPrice(), last.getCurrentPrice()) != 0;
    }

    private int compareBigDecimal(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        return a.compareTo(b);
    }

    private ProductPriceHistory pickLatestHistory(ProductPriceHistory a, ProductPriceHistory b) {
        LocalDateTime aChanged = a.getChangedAt();
        LocalDateTime bChanged = b.getChangedAt();
        if (aChanged != null && bChanged != null) {
            int cmp = aChanged.compareTo(bChanged);
            if (cmp > 0) {
                return a;
            }
            if (cmp < 0) {
                return b;
            }
        }
        Long aId = a.getId();
        Long bId = b.getId();
        if (aId != null && bId != null) {
            return aId >= bId ? a : b;
        }
        return a;
    }
}
