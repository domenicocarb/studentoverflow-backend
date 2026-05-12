package com.studentoverflow.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

// Tabella di associazione tra utenti e gruppi, con ruolo del membro
@Entity
@Table(name = "group_members",
        uniqueConstraints = @UniqueConstraint(columnNames = {"group_id", "user_id"}))
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Il gruppo a cui appartiene questo record
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private StudyGroup group;

    // L'utente membro del gruppo
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // MEMBER = membro normale; MODERATOR = può rimuovere membri
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private MemberRole role = MemberRole.MEMBER;

    // Momento in cui l'utente si è iscritto al gruppo
    @Column(name = "joined_at", updatable = false)
    private Instant joinedAt;

    @PrePersist
    protected void onCreate() {
        joinedAt = Instant.now();
    }

    // Ruoli possibili all'interno di un gruppo
    public enum MemberRole { MEMBER, MODERATOR }
}
