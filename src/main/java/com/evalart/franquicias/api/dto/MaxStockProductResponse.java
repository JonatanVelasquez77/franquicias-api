package com.evalart.franquicias.api.dto;

public record MaxStockProductResponse(
        Long branchId,
        String branchName,
        Long productId,
        String productName,
        int stock) {
}
