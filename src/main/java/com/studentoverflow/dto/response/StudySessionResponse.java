package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

// Sessione di studio restituita dalle API
@Getter
@Builder
public class StudySessionResponse {

    private final UUID uuid;
    private final String title;
    private final String description;
    private final UUID groupUuid;
    private final String groupName;
    private final UUID creatorUuid;
    private final String creatorFullName;
    private final Instant startTime;
    private final Instant endTime;
    private final String location;          // luogo fisico o link
    private final String status;            // PLANNED, ONGOING, DONE, CANCELLED
    private final long goingCount;          // quanti hanno risposto GOING
    private final String myRsvp;            // risposta dell'utente corrente (nullable)
    private final Instant createdAt;
}
