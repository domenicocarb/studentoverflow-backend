package com.studentoverflow.controller;

import com.studentoverflow.dto.request.UpdateProfileRequest;
import com.studentoverflow.dto.response.*;
import com.studentoverflow.entity.User;
import com.studentoverflow.security.UserPrincipal;
import com.studentoverflow.service.NotificationService;
import com.studentoverflow.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// Endpoint per il profilo utente, statistiche e notifiche personali
// Tutti richiedono autenticazione JWT
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final NotificationService notificationService;

    // GET /users/me → profilo dell'utente autenticato
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getMe(principal)));
    }

    // PUT /users/me → aggiorna nome e/o avatar
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                userService.updateProfile(principal, request)));
    }

    // GET /users/me/stats → statistiche personali
    @GetMapping("/me/stats")
    public ResponseEntity<ApiResponse<UserStatsResponse>> getStats(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getStats(principal)));
    }

    // GET /users/me/notifications?page=0&size=20 → lista paginata notifiche
    @GetMapping("/me/notifications")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> listNotifications(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        User user = userService.loadUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.listNotifications(principal, user, pageable)));
    }

    // PATCH /users/me/notifications/{uuid}/read → segna una notifica come letta
    @PatchMapping("/me/notifications/{uuid}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid) {
        User user = userService.loadUser(principal.getId());
        notificationService.markAsRead(principal, user, uuid);
        return ResponseEntity.ok(ApiResponse.ok("Notifica segnata come letta"));
    }

    // PATCH /users/me/notifications/read-all → segna tutte le notifiche come lette
    @PatchMapping("/me/notifications/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            @AuthenticationPrincipal UserPrincipal principal) {
        User user = userService.loadUser(principal.getId());
        notificationService.markAllAsRead(user);
        return ResponseEntity.ok(ApiResponse.ok("Tutte le notifiche segnate come lette"));
    }
}
