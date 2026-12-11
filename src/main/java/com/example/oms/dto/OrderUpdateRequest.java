package com.example.oms.dto;

public record OrderUpdateRequest(
        Long productTypeId,
        Long productId,
        String purchaseDate,
        String quantity
) {
}
