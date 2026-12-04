package com.labledger.dto;

import com.labledger.entity.enums.SampleStatus;
import jakarta.validation.constraints.NotNull;

public class SampleDtos {
    public record SampleRequest(
            @NotNull Long patientId,
            String sampleType,
            String notes
    ) {}

    public record SampleStatusUpdateRequest(@NotNull SampleStatus status) {}
}
