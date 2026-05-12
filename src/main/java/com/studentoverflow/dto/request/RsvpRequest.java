package com.studentoverflow.dto.request;

import com.studentoverflow.entity.SessionParticipant;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

// Risposta RSVP dell'utente a un invito a una sessione
@Getter @Setter
public class RsvpRequest {

    // Deve essere uno dei valori dell'enum: GOING, MAYBE, NOT_GOING
    @NotNull(message = "La risposta RSVP è obbligatoria")
    private SessionParticipant.RsvpStatus rsvpStatus;
}
