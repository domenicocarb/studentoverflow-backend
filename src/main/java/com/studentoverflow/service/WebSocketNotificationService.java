package com.studentoverflow.service;

import com.studentoverflow.dto.response.NotificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

// Invia notifiche in tempo reale agli utenti connessi via WebSocket/STOMP
// Il client si iscrive a: /user/queue/notifications
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationService {

    // SimpMessagingTemplate: fa parte di Spring WebSocket, invia messaggi STOMP
    private final SimpMessagingTemplate messagingTemplate;

    // Destinazione STOMP per le notifiche personali di un utente
    private static final String NOTIFICATION_DESTINATION = "/queue/notifications";

    // Invia una notifica a uno specifico utente tramite la sua email (il "name" STOMP)
    // Spring risolve "/user/{email}/queue/notifications" automaticamente
    public void sendToUser(String userEmail, NotificationResponse notification) {
        try {
            messagingTemplate.convertAndSendToUser(
                    userEmail,
                    NOTIFICATION_DESTINATION,
                    notification);
            log.debug("Notifica WebSocket inviata a {}: {}", userEmail, notification.getType());
        } catch (Exception e) {
            // Non propagare l'eccezione: se l'utente non è connesso la notifica è già nel DB
            log.warn("Impossibile inviare notifica WebSocket a {}: {}", userEmail, e.getMessage());
        }
    }
}
