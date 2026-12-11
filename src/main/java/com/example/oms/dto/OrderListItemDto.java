package com.example.oms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderListItemDto(
        Long id,
        String productName,
        BigDecimal productPrice,
        String productTypeName,
        LocalDateTime purchaseDate,
        Integer quantity,
        BigDecimal totalAmount
) {

    public OrderListItemDto(
            Long id,
            String productName,
            BigDecimal productPrice,
            String productTypeName,
            LocalDateTime purchaseDate,
            Integer quantity
    ) {
        this(
                id,
                productName,
                productPrice,
                productTypeName,
                purchaseDate,
                quantity,
                productPrice.multiply(BigDecimal.valueOf(quantity))
        );
    }
}
