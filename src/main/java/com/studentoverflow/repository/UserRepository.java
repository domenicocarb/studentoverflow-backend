package com.studentoverflow.repository;

import com.studentoverflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

// JpaRepository<User, Long>: Spring genera automaticamente le query CRUD
// Non devi scrivere nessuna query SQL per le operazioni base (save, findById, ecc.)
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring legge il nome del metodo e genera la query automaticamente:
    // SELECT * FROM users WHERE email = ?
    Optional<User> findByEmail(String email);

    // SELECT * FROM users WHERE uuid = ?
    Optional<User> findByUuid(UUID uuid);

    // Usato dopo il login Google per trovare l'utente esistente
    // SELECT * FROM users WHERE provider = ? AND provider_id = ?
    Optional<User> findByProviderAndProviderId(User.AuthProvider provider, String providerId);

    // SELECT COUNT(*) > 0 FROM users WHERE email = ?
    // Usato nella registrazione per evitare email duplicate
    boolean existsByEmail(String email);
}