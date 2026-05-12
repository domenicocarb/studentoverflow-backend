package com.studentoverflow.repository;

import com.studentoverflow.entity.StudyGroup;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {

    // Trova un gruppo tramite UUID pubblico
    Optional<StudyGroup> findByUuid(UUID uuid);

    // Lista paginata di gruppi pubblici; filtro opzionale per materia
    // La query JPQL usa LOWER() per rendere la ricerca case-insensitive
    @Query("SELECT g FROM StudyGroup g WHERE g.isPublic = true " +
           "AND (:subject IS NULL OR LOWER(g.subject) = LOWER(:subject))")
    Page<StudyGroup> findPublicGroups(@Param("subject") String subject, Pageable pageable);

    // Tutti i gruppi di cui l'utente è membro (tramite la tabella group_members)
    @Query("SELECT gm.group FROM GroupMember gm WHERE gm.user.id = :userId")
    Page<StudyGroup> findGroupsByUserId(@Param("userId") Long userId, Pageable pageable);
}
