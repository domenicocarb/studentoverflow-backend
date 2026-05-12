package com.studentoverflow.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.util.UUID;

// @Entity dice a JPA che questa classe corrisponde a una tabella nel DB
// @Table specifica il nome della tabella e i vincoli (email univoca)
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
@Getter @Setter          // Lombok genera tutti i getter e setter
@NoArgsConstructor       // Lombok genera il costruttore vuoto (richiesto da JPA)
@AllArgsConstructor      // Lombok genera il costruttore con tutti i campi
@Builder                 // Lombok abilita il pattern Builder: User.builder().email("...").build()
public class User {

    // Chiave primaria auto-incrementale (1, 2, 3...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // UUID pubblico: esposto nelle API al posto dell'id numerico (più sicuro)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, updatable = false, columnDefinition = "VARCHAR(36)")
    private UUID uuid;

    // Email usata per il login, deve essere unica nel DB
    @Column(nullable = false, length = 255)
    private String email;

    // Password cifrata con BCrypt (null se l'utente usa Google OAuth2)
    @Column(name = "password_hash", length = 255)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    // URL dell'immagine profilo (opzionale)
    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    // LOCAL = registrazione classica, GOOGLE = login con Google
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AuthProvider provider = AuthProvider.LOCAL;

    // ID restituito da Google dopo il login OAuth2
    @Column(name = "provider_id", length = 255)
    private String providerId;

    // Ruolo dell'utente nel sistema
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Role role = Role.STUDENT;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // @PrePersist: eseguito automaticamente da JPA prima del primo salvataggio
    @PrePersist
    protected void onCreate() {
        if (uuid == null) uuid = UUID.randomUUID();
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    // @PreUpdate: eseguito automaticamente da JPA ad ogni aggiornamento
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // ── Enum annidati ────────────────────────────────────────
    // Salvati come stringhe nel DB ("LOCAL", "GOOGLE")
    public enum AuthProvider { LOCAL, GOOGLE }

    // Salvati come stringhe nel DB ("STUDENT", "ADMIN")
    public enum Role { STUDENT, ADMIN }
}
