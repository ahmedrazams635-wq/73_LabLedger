package com.labledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class InventoryDtos {
    public record InventoryItemRequest(
            @NotBlank String name,
            String category,
            String unitOfMeasure,
            @NotNull Integer quantityOnHand,
            @NotNull Integer reorderLevel,
            String supplier,
            LocalDate expiryDate
    ) {}

    public record StockTransactionRequest(
            @NotNull Integer quantity,
            String reference
    ) {}
}
