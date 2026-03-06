package com.example.SaleCampaign.service;

import com.example.SaleCampaign.dto.CreateProductRequestDTO;
import com.example.SaleCampaign.dto.PaginationResponse;
import com.example.SaleCampaign.dto.ProductPriceHistoryResponseDTO;
import com.example.SaleCampaign.dto.ProductResponseDTO;
import com.example.SaleCampaign.entity.ProductModel;
import com.example.SaleCampaign.entity.ProductPriceHistory;
import com.example.SaleCampaign.repository.ProductPriceHistoryRepository;
import com.example.SaleCampaign.repository.ProductRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);


    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPriceHistoryRepository productPriceHistoryRepository;

    @Transactional
    public ProductResponseDTO addProduct(CreateProductRequestDTO dto) {


        BigDecimal totalDiscount = normalizeDiscount(dto.getDiscount());
        BigDecimal finalPrice =
                calculateDiscountedPrice(dto.getMrp(), totalDiscount);

        ProductModel product = new ProductModel();
        product.setProductName(dto.getProductName());
        product.setMrp(dto.getMrp());
        product.setBaseDiscount(dto.getDiscount());
        product.setCampaignDiscount(BigDecimal.ZERO);
        product.setCurrentPrice(finalPrice);
        product.setInventory(dto.getInventory());

        ProductModel saved = productRepository.save(product);

        // Save history
        ProductPriceHistory history = new ProductPriceHistory();
        history.setProduct(saved);
        history.setMrp(saved.getMrp());
        history.setDiscount(getTotalDiscount(saved));
        history.setCurrentPrice(saved.getCurrentPrice());
        history.setChangedAt(LocalDateTime.now());

        productPriceHistoryRepository.save(history);

        return new ProductResponseDTO(
                saved.getId(),
                saved.getProductName(),
                saved.getCurrentPrice(),
                getTotalDiscount(saved),
                saved.getInventory()
        );
    }

    public PaginationResponse<ProductResponseDTO> getAllProducts(Pageable pageable) {

        Page<ProductModel> productPage = productRepository.findAll(pageable);

        Page<ProductResponseDTO> dtoPage = productPage.map(product ->
                new ProductResponseDTO(
                        product.getId(),
                        product.getProductName(),
                        product.getCurrentPrice(),
                        getTotalDiscount(product),
                        product.getInventory()
                )
        );

        return new PaginationResponse<>(
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.getContent()
        );
    }

    public PaginationResponse<ProductPriceHistoryResponseDTO> getProductPriceHistory(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + productId);
        }

        Page<ProductPriceHistory> historyPage = productPriceHistoryRepository
                .findByProductIdOrderByChangedAtDesc(productId, pageable);

        Page<ProductPriceHistoryResponseDTO> dtoPage = historyPage.map(history ->
                new ProductPriceHistoryResponseDTO(
                        history.getId(),
                        history.getMrp(),
                        history.getDiscount(),
                        history.getCurrentPrice(),
                        history.getChangedAt()
                )
        );

        return new PaginationResponse<>(
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.getContent()
        );
    }

    private BigDecimal calculateDiscountedPrice(BigDecimal mrp, BigDecimal discount) {
        BigDecimal normalized = normalizeDiscount(discount);
        return mrp
                .multiply(HUNDRED.subtract(normalized))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    public ProductResponseDTO getProduct(@Positive(message = "productId must be > 0") Long productId) {


        ProductModel product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + productId
                ));

        return new ProductResponseDTO(
                product.getId(),
                product.getProductName(),
                product.getCurrentPrice(),
                getTotalDiscount(product),
                product.getInventory()
        );
    }

    @Transactional
    public List<ProductResponseDTO> saveProducts(List<@Valid CreateProductRequestDTO> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "products list is required");
        }

        List<ProductModel> products = dtos.stream()
                .map(dto -> {

                    BigDecimal totalDiscount = normalizeDiscount(dto.getDiscount());
                    BigDecimal finalPrice = calculateDiscountedPrice(
                            dto.getMrp(),
                            totalDiscount
                    );

                    ProductModel product = new ProductModel();
                    product.setProductName(dto.getProductName());
                    product.setMrp(dto.getMrp());
                    product.setBaseDiscount(dto.getDiscount());
                    product.setCampaignDiscount(BigDecimal.ZERO);
                    product.setCurrentPrice(finalPrice);
                    product.setInventory(dto.getInventory());

                    return product;
                })
                .toList();

        List<ProductModel> savedProducts = productRepository.saveAll(products);

        LocalDateTime changedAt = LocalDateTime.now();
        List<ProductPriceHistory> historyList = savedProducts.stream()
                .map(product -> {
                    ProductPriceHistory history = new ProductPriceHistory();
                    history.setProduct(product);
                    history.setMrp(product.getMrp());
                    history.setDiscount(getTotalDiscount(product));
                    history.setCurrentPrice(product.getCurrentPrice());
                    history.setChangedAt(changedAt);
                    return history;
                })
                .toList();

        productPriceHistoryRepository.saveAll(historyList);

        return savedProducts.stream()
                .map(product -> new ProductResponseDTO(
                        product.getId(),
                        product.getProductName(),
                        product.getCurrentPrice(),
                        getTotalDiscount(product),
                        product.getInventory()
                )).toList();

    }

    private BigDecimal getTotalDiscount(ProductModel product) {
        BigDecimal base = product.getBaseDiscount() == null ? BigDecimal.ZERO : product.getBaseDiscount();
        BigDecimal campaign = product.getCampaignDiscount() == null ? BigDecimal.ZERO : product.getCampaignDiscount();
        return normalizeDiscount(base.add(campaign));
    }

    private BigDecimal normalizeDiscount(BigDecimal discount) {
        if (discount == null) {
            return BigDecimal.ZERO;
        }
        if (discount.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (discount.compareTo(HUNDRED) > 0) {
            return HUNDRED;
        }
        return discount;
    }
}
