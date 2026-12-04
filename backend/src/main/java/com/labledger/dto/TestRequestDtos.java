package com.labledger.dto;

import com.labledger.entity.enums.Priority;
import jakarta.validation.constraints.NotNull;

public class TestRequestDtos {
    public record CreateTestRequest(
            @NotNull Long sampleId,
            @NotNull Long testTypeId,
            Priority priority
    ) {}

    public record AssignTechnicianRequest(@NotNull Long technicianId) {}
}
