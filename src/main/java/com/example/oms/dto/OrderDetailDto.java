package com.example.oms.dto;

public record OrderDetailDto(
        Long id,
        Long productTypeId,
        Long productId,
        String purchaseDate,
        Integer quantity
) {
}
