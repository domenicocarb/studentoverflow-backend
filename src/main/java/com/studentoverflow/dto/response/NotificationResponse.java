package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

// Singola notifica restituita in /users/me/notifications
@Getter
@Builder
public class NotificationResponse {

    private final UUID uuid;
    private final String type;          // SESSION_CREATED, MEMBER_JOINED, ecc.
    private final String message;       // testo leggibile
    private final String referenceId;   // UUID dell'entità correlata
    private final boolean isRead;
    private final Instant createdAt;
}
