package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

// Risposta restituita dopo login o refresh token:
// contiene access token (breve durata) e refresh token (lunga durata)
@Getter
@Builder
public class AuthResponse {

    // JWT da includere nell'header Authorization: Bearer <accessToken>
    private final String accessToken;

    // JWT a lunga durata; usato solo per ottenere un nuovo access token
    private final String refreshToken;

    // Tipo di token: sempre "Bearer" per conformità OAuth2
    @Builder.Default
    private final String tokenType = "Bearer";
}
