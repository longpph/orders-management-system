package com.example.oms.repository;

import com.example.oms.dto.ProductTypeDto;
import com.example.oms.model.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductTypeRepository extends JpaRepository<ProductType, Long> {

    @Query("SELECT new com.example.oms.dto.ProductTypeDto(pt.id, pt.name) FROM ProductType pt ORDER BY pt.id ASC")
    List<ProductTypeDto> findAllProductTypeDtos();
}
