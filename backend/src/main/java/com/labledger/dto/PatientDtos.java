package com.labledger.dto;

import com.labledger.entity.enums.Gender;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public class PatientDtos {
    public record PatientRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            LocalDate dateOfBirth,
            Gender gender,
            String phone,
            String email,
            String address
    ) {}
}
