package com.studentoverflow.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

// Dati per creare una nuova sessione di studio in un gruppo
@Getter @Setter
public class CreateSessionRequest {

    @NotBlank(message = "Il titolo è obbligatorio")
    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    // @Future: la data di inizio deve essere nel futuro
    @NotNull(message = "La data di inizio è obbligatoria")
    @Future(message = "La data di inizio deve essere nel futuro")
    private Instant startTime;

    @NotNull(message = "La data di fine è obbligatoria")
    private Instant endTime;

    // Luogo fisico o link di videochiamata (entrambi opzionali)
    @Size(max = 500)
    private String location;
}
