package com.labledger.dto;

import com.labledger.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 64) String username,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 6) String password,
            @NotBlank String fullName,
            @NotBlank String role
    ) {}

    public record AuthResponse(String token, String username, String fullName, Role role) {}
}
