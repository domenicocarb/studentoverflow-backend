package com.studentoverflow.repository;

import com.studentoverflow.entity.User;
import com.studentoverflow.entity.UserStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserStatsRepository extends JpaRepository<UserStats, Long> {

    // Recupera le statistiche associate a un utente
    Optional<UserStats> findByUser(User user);
}
