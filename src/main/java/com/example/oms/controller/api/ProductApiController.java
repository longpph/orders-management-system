package com.example.oms.controller.api;

import com.example.oms.dto.ProductOptionDto;
import com.example.oms.dto.ProductTypeDto;
import com.example.oms.service.ProductCatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ProductApiController {

    private final ProductCatalogService productCatalogService;

    public ProductApiController(ProductCatalogService productCatalogService) {
        this.productCatalogService = productCatalogService;
    }

    @GetMapping("/product-types")
    public ResponseEntity<List<ProductTypeDto>> getAllProductTypes() {
        return ResponseEntity.ok(productCatalogService.getAllProductTypes());
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductOptionDto>> getProductsByType(
            @RequestParam("productTypeId") Long productTypeId
    ) {
        return ResponseEntity.ok(productCatalogService.getProductsByTypeId(productTypeId));
    }
}
