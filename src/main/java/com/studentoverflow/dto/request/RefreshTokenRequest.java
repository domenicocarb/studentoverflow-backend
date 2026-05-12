package com.studentoverflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

// Il client invia il refresh token per ottenere un nuovo access token
@Getter @Setter
public class RefreshTokenRequest {

    @NotBlank(message = "Il refresh token è obbligatorio")
    private String refreshToken;
}
