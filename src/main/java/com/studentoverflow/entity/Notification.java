package com.studentoverflow.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

// Notifica generata automaticamente da eventi di sistema
@Entity
@Table(name = "notifications")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // UUID pubblico esposto nelle API
    @Column(nullable = false, updatable = false, length = 36)
    private UUID uuid;

    // L'utente che deve ricevere questa notifica
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Categoria della notifica (usata anche per l'icona nel frontend)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationType type;

    // Testo leggibile della notifica (es. "Mario si è iscritto al tuo gruppo")
    @Column(nullable = false, length = 500)
    private String message;

    // ID dell'entità correlata: può essere l'UUID del gruppo, della sessione, ecc.
    @Column(name = "reference_id", length = 36)
    private String referenceId;

    // false = non ancora letta; true = l'utente ha visto la notifica
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean isRead = false;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (uuid == null) uuid = UUID.randomUUID();
        createdAt = Instant.now();
    }

    // Tipi di evento che generano una notifica
    public enum NotificationType {
        SESSION_CREATED,   // una nuova sessione è stata pianificata nel gruppo
        MEMBER_JOINED,     // un nuovo membro si è iscritto al gruppo
        SESSION_REMINDER,  // la sessione sta per iniziare
        MSG_MENTION        // l'utente è stato menzionato in chat
    }
}
