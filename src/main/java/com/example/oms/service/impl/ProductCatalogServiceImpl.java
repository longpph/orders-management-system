package com.example.oms.service.impl;

import com.example.oms.dto.ProductOptionDto;
import com.example.oms.dto.ProductTypeDto;
import com.example.oms.repository.ProductRepository;
import com.example.oms.repository.ProductTypeRepository;
import com.example.oms.service.ProductCatalogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductCatalogServiceImpl implements ProductCatalogService {

    private final ProductTypeRepository productTypeRepository;
    private final ProductRepository productRepository;

    public ProductCatalogServiceImpl(
            ProductTypeRepository productTypeRepository,
            ProductRepository productRepository
    ) {
        this.productTypeRepository = productTypeRepository;
        this.productRepository = productRepository;
    }

    @Override
    public List<ProductTypeDto> getAllProductTypes() {
        return productTypeRepository.findAllProductTypeDtos();
    }

    @Override
    public List<ProductOptionDto> getProductsByTypeId(Long productTypeId) {
        if (productTypeId == null) {
            return Collections.emptyList();
        }
        return productRepository.findOptionsByProductTypeId(productTypeId);
    }
}
