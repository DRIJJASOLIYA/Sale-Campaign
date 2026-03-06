package com.example.SaleCampaign.service;

import com.example.SaleCampaign.dto.CampaignDiscountRequestDTO;
import com.example.SaleCampaign.dto.CampaignDiscountResponseDTO;
import com.example.SaleCampaign.dto.CampaignRequestDTO;
import com.example.SaleCampaign.dto.CampaignResponseDTO;
import com.example.SaleCampaign.entity.CampaignProduct;
import com.example.SaleCampaign.entity.CampaignModel;
import com.example.SaleCampaign.entity.ProductModel;
import com.example.SaleCampaign.repository.CampaignRepository;
import com.example.SaleCampaign.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Service
public class CampaignService {

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private ProductRepository productRepository;


    public CampaignResponseDTO createCampaign(CampaignRequestDTO campaignRequestDTO) {
        if (campaignRequestDTO.getStartDate() == null || campaignRequestDTO.getEndDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "startDate and endDate are required"
            );
        }

        if (campaignRequestDTO.getCampaignDiscount() == null || campaignRequestDTO.getCampaignDiscount().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "campaignDiscount is required"
            );
        }

        if (!campaignRequestDTO.getEndDate().isAfter(campaignRequestDTO.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "endDate must be after startDate"
            );
        }

        CampaignModel campaignModel = new CampaignModel();
        campaignModel.setTitle(campaignRequestDTO.getTitle());
        campaignModel.setStartDate(campaignRequestDTO.getStartDate());
        campaignModel.setEndDate(campaignRequestDTO.getEndDate());
        campaignModel.setStatus(resolveStatus(campaignRequestDTO.getStartDate(), campaignRequestDTO.getEndDate()));

        List<CampaignProduct> campaignProducts = new ArrayList<>();
        Set<Long> seenProductIds = new HashSet<>();
        for (CampaignDiscountRequestDTO discountDTO : campaignRequestDTO.getCampaignDiscount()) {
            if (discountDTO == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "campaignDiscount item must not be null"
                );
            }

            if (!seenProductIds.add(discountDTO.getProductId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate productId in campaignDiscount: " + discountDTO.getProductId()
                );
            }

            ProductModel product = productRepository.findById(discountDTO.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + discountDTO.getProductId()
                    ));

            CampaignProduct campaignProduct = new CampaignProduct();
            campaignProduct.setCampaign(campaignModel);
            campaignProduct.setProduct(product);
            campaignProduct.setDiscount(discountDTO.getDiscount());
            campaignProducts.add(campaignProduct);
        }
        campaignModel.setCampaignProducts(campaignProducts);

        CampaignModel savedCampaign = campaignRepository.save(campaignModel);
        List<CampaignProduct> savedCampaignProducts = savedCampaign.getCampaignProducts() == null
                ? Collections.emptyList()
                : savedCampaign.getCampaignProducts();

        List<CampaignDiscountResponseDTO> discounts = savedCampaignProducts.stream()
                .map(product -> new CampaignDiscountResponseDTO(
                        product.getProduct().getId(),
                        product.getDiscount()
                ))
                .collect(Collectors.toList());
        return new CampaignResponseDTO(
                savedCampaign.getId(),
                savedCampaign.getTitle(),
                savedCampaign.getStartDate(),
                savedCampaign.getEndDate(),
                savedCampaign.getStatus(),
                discounts
        );
    }

    private String resolveStatus(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate) {
        LocalDate today = LocalDate.now();
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.toLocalDate();
        if (end.isBefore(today)) {
            return "ENDED";
        }
        if (!today.isBefore(start) && !today.isAfter(end)) {
            return "ACTIVE";
        }
        return "SCHEDULED";
    }
}
