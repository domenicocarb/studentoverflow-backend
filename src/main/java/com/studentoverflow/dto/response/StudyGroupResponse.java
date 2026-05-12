package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

// Rappresentazione di un gruppo di studio nelle risposte API
@Getter
@Builder
public class StudyGroupResponse {

    private final UUID uuid;
    private final String name;
    private final String description;
    private final String subject;
    private final int maxMembers;
    private final boolean isPublic;
    private final long memberCount;        // numero attuale di membri
    private final UUID ownerUuid;          // UUID pubblico del proprietario
    private final String ownerFullName;
    private final Instant createdAt;
}
