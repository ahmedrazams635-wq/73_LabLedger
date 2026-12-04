package com.labledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TestResultDtos {
    public record RecordResultRequest(
            @NotNull Long testRequestId,
            @NotBlank String resultValue,
            String unit,
            String comments
    ) {}

    public record ReviewResultRequest(
            @NotNull boolean approve,
            String comments
    ) {}
}
