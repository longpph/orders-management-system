package com.example.oms.service;

import com.example.oms.dto.ProductOptionDto;
import com.example.oms.dto.ProductTypeDto;

import java.util.List;

public interface ProductCatalogService {

    List<ProductTypeDto> getAllProductTypes();

    List<ProductOptionDto> getProductsByTypeId(Long productTypeId);
}
