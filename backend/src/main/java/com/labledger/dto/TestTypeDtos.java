package com.labledger.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class TestTypeDtos {
    public record TestTypeRequest(
            @NotBlank String code,
            @NotBlank String name,
            String category,
            String unit,
            Double referenceRangeLow,
            Double referenceRangeHigh,
            String referenceRangeText,
            BigDecimal price
    ) {}
}
