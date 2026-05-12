package com.studentoverflow.repository;

import com.studentoverflow.entity.SessionParticipant;
import com.studentoverflow.entity.StudySession;
import com.studentoverflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SessionParticipantRepository extends JpaRepository<SessionParticipant, Long> {

    // Trova la risposta RSVP di un utente per una sessione specifica
    Optional<SessionParticipant> findBySessionAndUser(StudySession session, User user);

    // Verifica se l'utente ha già risposto (per decidere se creare o aggiornare)
    boolean existsBySessionAndUser(StudySession session, User user);
}
