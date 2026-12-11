package com.example.oms.repository;

import com.example.oms.dto.ProductOptionDto;
import com.example.oms.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            SELECT new com.example.oms.dto.ProductOptionDto(p.id, p.name, p.price)
            FROM Product p
            WHERE p.productType.id = :productTypeId
            ORDER BY p.name ASC
            """)
    List<ProductOptionDto> findOptionsByProductTypeId(@Param("productTypeId") Long productTypeId);

    @Query("""
            SELECT p
            FROM Product p
            JOIN FETCH p.productType
            WHERE p.id = :id
            """)
    Optional<Product> findByIdWithProductType(@Param("id") Long id);
}
