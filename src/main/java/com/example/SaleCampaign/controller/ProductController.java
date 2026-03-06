package com.example.SaleCampaign.controller;

import com.example.SaleCampaign.dto.CreateProductRequestDTO;
import com.example.SaleCampaign.dto.PaginationResponse;
import com.example.SaleCampaign.dto.ProductPriceHistoryResponseDTO;
import com.example.SaleCampaign.dto.ProductResponseDTO;
import com.example.SaleCampaign.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponseDTO> addProduct(@Valid @RequestBody CreateProductRequestDTO createProductRequestDTO) {
        return ResponseEntity.ok(productService.addProduct(createProductRequestDTO));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponseDTO> getProduct(@PathVariable @Positive(message = "productId must be > 0") Long productId) {
        return ResponseEntity.ok(productService.getProduct(productId));
    }

    @GetMapping
    public ResponseEntity<PaginationResponse<ProductResponseDTO>> getAllProducts(@PageableDefault(size = 10 , sort = "id") Pageable pageable) {
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    @GetMapping("/{productId}/price-history")
    public ResponseEntity<PaginationResponse<ProductPriceHistoryResponseDTO>> getProductPriceHistory(
            @PathVariable @Positive(message = "productId must be > 0") Long productId,
            @PageableDefault(size = 10 , sort = "changedAt") Pageable pageable
    ) {
        return ResponseEntity.ok(productService.getProductPriceHistory(productId, pageable));
    }

    @PostMapping("/saveproducts")
    public ResponseEntity<List<ProductResponseDTO>> saveProducts(
            @Valid @RequestBody @jakarta.validation.constraints.NotEmpty(message = "products list is required")
            List<CreateProductRequestDTO> createProductRequestDTOs
    ) {
        return ResponseEntity.ok(productService.saveProducts(createProductRequestDTOs));
    }
}
