package com.studentoverflow.repository;

import com.studentoverflow.entity.StudyGroup;
import com.studentoverflow.entity.StudySession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    Optional<StudySession> findByUuid(UUID uuid);

    // Sessioni paginata di un gruppo specifico, ordinate per data
    Page<StudySession> findByGroupOrderByStartTimeAsc(StudyGroup group, Pageable pageable);

    // Sessioni future dell'utente (calendario personale): include tutti i gruppi
    // in cui è membro e le sessioni a cui ha risposto GOING o MAYBE.
    // L'enum CANCELLED viene passato come parametro: Hibernate 6 non risolve
    // i path delle enum nested con la notazione puntata nelle query JPQL.
    @Query("""
            SELECT s FROM StudySession s
            JOIN SessionParticipant sp ON sp.session = s AND sp.user.id = :userId
            WHERE s.startTime > :now
            AND s.status != :cancelled
            ORDER BY s.startTime ASC
            """)
    List<StudySession> findUpcomingSessionsForUser(@Param("userId") Long userId,
                                                    @Param("now") Instant now,
                                                    @Param("cancelled") StudySession.SessionStatus cancelled);

    // Sessioni che iniziano tra 'from' e 'to': usate per inviare i reminder
    List<StudySession> findByStartTimeBetweenAndStatus(
            Instant from, Instant to, StudySession.SessionStatus status);
}
