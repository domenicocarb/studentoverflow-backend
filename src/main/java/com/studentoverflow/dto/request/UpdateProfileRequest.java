package com.studentoverflow.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

// Dati modificabili del profilo utente; tutti i campi sono opzionali
@Getter @Setter
public class UpdateProfileRequest {

    @Size(max = 100, message = "Il nome non può superare 100 caratteri")
    private String fullName;

    // URL dell'immagine caricata in precedenza (es. su un CDN)
    @Size(max = 500, message = "L'URL dell'avatar non può superare 500 caratteri")
    private String avatarUrl;
}
