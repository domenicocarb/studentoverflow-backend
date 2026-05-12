package com.studentoverflow.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

// Dati modificabili di una sessione; tutti i campi sono opzionali
@Getter @Setter
public class UpdateSessionRequest {

    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    private Instant startTime;
    private Instant endTime;

    @Size(max = 500)
    private String location;

    // Permette di cancellare la sessione tramite aggiornamento dello stato
    private String status;
}
