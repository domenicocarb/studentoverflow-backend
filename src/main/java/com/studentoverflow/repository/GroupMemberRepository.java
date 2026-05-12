package com.studentoverflow.repository;

import com.studentoverflow.entity.GroupMember;
import com.studentoverflow.entity.StudyGroup;
import com.studentoverflow.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    // Trova il record di appartenenza di un utente in un gruppo specifico
    Optional<GroupMember> findByGroupAndUser(StudyGroup group, User user);

    // Verifica se l'utente è già membro del gruppo (evita iscrizioni duplicate)
    boolean existsByGroupAndUser(StudyGroup group, User user);

    // Lista paginata dei membri di un gruppo con i loro ruoli
    Page<GroupMember> findByGroup(StudyGroup group, Pageable pageable);

    // Conta i membri di un gruppo (usato per verificare il limite maxMembers)
    long countByGroup(StudyGroup group);
}
