package com.studentoverflow.controller;

// Le notifiche sono gestite in UserController sotto /users/me/notifications
// Questo file è mantenuto vuoto per futuri endpoint admin (es. invio notifiche manuali)
// e per ricevere eventi dal microservizio Node.js (es. MSG_MENTION via HTTP interno)

import com.studentoverflow.dto.response.ApiResponse;
import com.studentoverflow.dto.response.NotificationResponse;
import com.studentoverflow.entity.Notification;
import com.studentoverflow.entity.User;
import com.studentoverflow.security.UserPrincipal;
import com.studentoverflow.service.NotificationService;
import com.studentoverflow.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// Endpoint interni e admin per la gestione delle notifiche
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    // POST /notifications/mention → chiamato dal microservizio Node.js quando
    // un utente viene menzionato in chat; crea una notifica MSG_MENTION
    // Protetto da ROLE_ADMIN in attesa di autenticazione service-to-service
    @PostMapping("/mention")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> notifyMention(
            @RequestParam UUID targetUserUuid,
            @RequestParam String message,
            @RequestParam String referenceId) {

        User target = userService.loadUserByUuid(targetUserUuid);

        // Crea la notifica di menzione e la invia via WebSocket se l'utente è connesso
        notificationService.createMentionNotification(target, message, referenceId);
        return ResponseEntity.ok(ApiResponse.ok("Notifica di menzione inviata"));
    }
}
