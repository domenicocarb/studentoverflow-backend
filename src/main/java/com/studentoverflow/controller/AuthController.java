package com.studentoverflow.controller;

import com.studentoverflow.dto.request.LoginRequest;
import com.studentoverflow.dto.request.RefreshTokenRequest;
import com.studentoverflow.dto.request.RegisterRequest;
import com.studentoverflow.dto.response.ApiResponse;
import com.studentoverflow.dto.response.AuthResponse;
import com.studentoverflow.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Endpoint pubblici per registrazione, login e rinnovo token
// Nessuna autenticazione richiesta (configurata in SecurityConfig)
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // POST /auth/register → crea account e restituisce i token
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse tokens = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(tokens, "Registrazione completata"));
    }

    // POST /auth/login → verifica credenziali e restituisce i token
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
    }

    // POST /auth/refresh → scambia un refresh token valido con una nuova coppia di token
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.refresh(request)));
    }
}
