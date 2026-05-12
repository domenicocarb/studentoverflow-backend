package com.studentoverflow.repository;

import com.studentoverflow.entity.Notification;
import com.studentoverflow.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByUuid(UUID uuid);

    // Notifiche paginata dell'utente, dalla più recente
    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    // Segna tutte le notifiche non lette di un utente come lette con una sola query
    // @Modifying: necessario per le query di UPDATE/DELETE con JPQL
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user = :user AND n.isRead = false")
    void markAllAsReadForUser(@Param("user") User user);

    // Conta le notifiche non lette (badge nel frontend)
    long countByUserAndIsReadFalse(User user);
}
