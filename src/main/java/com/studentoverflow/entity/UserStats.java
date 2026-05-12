package com.studentoverflow.entity;

import jakarta.persistence.*;
import lombok.*;

// Statistiche aggregate dell'utente; aggiornate ad ogni evento rilevante
@Entity
@Table(name = "user_stats")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relazione 1-a-1 con l'utente: ogni utente ha esattamente un record di stats
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Numero di gruppi a cui l'utente partecipa attivamente
    @Column(name = "groups_count", nullable = false)
    @Builder.Default
    private int groupsCount = 0;

    // Numero totale di sessioni a cui ha risposto GOING o MAYBE
    @Column(name = "sessions_count", nullable = false)
    @Builder.Default
    private int sessionsCount = 0;

    // Numero di messaggi inviati in chat (aggiornato dal microservizio Node.js)
    @Column(name = "messages_count", nullable = false)
    @Builder.Default
    private int messagesCount = 0;

    // Ore di studio accumulate (somma delle durate delle sessioni DONE)
    @Column(name = "study_hours", nullable = false)
    @Builder.Default
    private double studyHours = 0.0;
}
