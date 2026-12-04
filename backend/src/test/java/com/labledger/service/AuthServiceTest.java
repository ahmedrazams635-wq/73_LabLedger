package com.labledger.service;

import com.labledger.dto.AuthDtos.RegisterRequest;
import com.labledger.exception.DuplicateResourceException;
import com.labledger.repository.UserRepository;
import com.labledger.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void rejectsDuplicateUsername() {
        when(userRepository.existsByUsername("admin")).thenReturn(true);

        RegisterRequest request = new RegisterRequest("admin", "a@b.com", "Password123!", "Admin User", "ADMINISTRATOR");

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class);
    }
}
