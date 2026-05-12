package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

// Un singolo membro del gruppo con ruolo e data di iscrizione
@Getter
@Builder
public class GroupMemberResponse {

    private final UUID userUuid;
    private final String fullName;
    private final String avatarUrl;
    private final String role;       // "MEMBER" o "MODERATOR"
    private final Instant joinedAt;
}
