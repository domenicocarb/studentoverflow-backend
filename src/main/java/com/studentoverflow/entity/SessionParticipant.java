package com.studentoverflow.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

// Risposta RSVP di un utente a una sessione di studio
@Entity
@Table(name = "session_participants",
        uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "user_id"}))
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // La sessione a cui si riferisce la risposta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private StudySession session;

    // L'utente che ha risposto
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Risposta dell'utente all'invito
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RsvpStatus rsvpStatus = RsvpStatus.GOING;

    // Momento in cui l'utente ha risposto
    @Column(name = "responded_at")
    private Instant respondedAt;

    @PrePersist
    @PreUpdate
    protected void onRespond() {
        respondedAt = Instant.now();
    }

    // Tre possibili risposte all'invito
    public enum RsvpStatus { GOING, MAYBE, NOT_GOING }
}
