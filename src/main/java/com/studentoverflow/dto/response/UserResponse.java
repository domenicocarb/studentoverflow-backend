package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

// Profilo utente restituito dalle API; non espone mai password o id interno
@Getter
@Builder
public class UserResponse {

    private final UUID uuid;
    private final String email;
    private final String fullName;
    private final String avatarUrl;
    private final String role;       // "STUDENT" o "ADMIN"
    private final String provider;   // "LOCAL" o "GOOGLE"
    private final Instant createdAt;
}
