package com.studentoverflow.dto.response;

import lombok.Builder;
import lombok.Getter;

// Statistiche personali dell'utente esposte in /users/me/stats
@Getter
@Builder
public class UserStatsResponse {

    private final int groupsCount;    // gruppi a cui partecipa
    private final int sessionsCount;  // sessioni con RSVP GOING/MAYBE
    private final int messagesCount;  // messaggi inviati in chat
    private final double studyHours;  // ore di studio accumulate
}
