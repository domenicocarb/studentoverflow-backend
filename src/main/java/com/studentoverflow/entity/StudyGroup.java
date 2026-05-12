package com.studentoverflow.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Rappresenta un gruppo di studio creato da un utente
@Entity
@Table(name = "study_groups")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // UUID pubblico esposto nelle API — @JdbcTypeCode forza VARCHAR(36) su MySQL
    // (Hibernate 6 usa binary(16) di default, incompatibile con colonne VARCHAR esistenti)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, updatable = false, columnDefinition = "VARCHAR(36)")
    private UUID uuid;

    @Column(nullable = false, length = 100)
    private String name;

    // Descrizione opzionale del gruppo
    @Column(columnDefinition = "TEXT")
    private String description;

    // Materia o disciplina del gruppo (es. "Matematica", "Fisica")
    @Column(nullable = false, length = 100)
    private String subject;

    // Numero massimo di membri; 0 = illimitato
    @Column(name = "max_members", nullable = false)
    @Builder.Default
    private int maxMembers = 0;

    // true = visibile nella lista pubblica; false = solo su invito
    @Column(name = "is_public", nullable = false)
    @Builder.Default
    private boolean isPublic = true;

    // Chi ha creato il gruppo; LAZY = non caricato finché non serve
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    // Lista dei membri associati al gruppo
    // mappedBy = campo in GroupMember che gestisce la FK
    // cascade = le operazioni sul gruppo si propagano ai membri
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<GroupMember> members = new ArrayList<>();

    // Lista delle sessioni di studio associate al gruppo
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudySession> sessions = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        if (uuid == null) uuid = UUID.randomUUID();
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
