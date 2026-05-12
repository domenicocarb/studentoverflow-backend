package com.studentoverflow.controller;

import com.studentoverflow.dto.request.CreateSessionRequest;
import com.studentoverflow.dto.request.RsvpRequest;
import com.studentoverflow.dto.request.UpdateSessionRequest;
import com.studentoverflow.dto.response.*;
import com.studentoverflow.security.UserPrincipal;
import com.studentoverflow.service.StudySessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Endpoint per le sessioni di studio all'interno di un gruppo
// e per il calendario personale dell'utente
@RestController
@RequiredArgsConstructor
public class StudySessionController {

    private final StudySessionService sessionService;

    // POST /groups/{groupUuid}/sessions → crea una sessione nel gruppo
    @PostMapping("/groups/{groupUuid}/sessions")
    public ResponseEntity<ApiResponse<StudySessionResponse>> createSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupUuid,
            @Valid @RequestBody CreateSessionRequest request) {
        StudySessionResponse session = sessionService.createSession(principal, groupUuid, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(session));
    }

    // GET /groups/{groupUuid}/sessions?page=0&size=10 → lista paginata sessioni del gruppo
    @GetMapping("/groups/{groupUuid}/sessions")
    public ResponseEntity<ApiResponse<PageResponse<StudySessionResponse>>> listGroupSessions(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupUuid,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                sessionService.listGroupSessions(groupUuid, principal, pageable)));
    }

    // GET /sessions/{uuid} → dettaglio sessione
    @GetMapping("/sessions/{uuid}")
    public ResponseEntity<ApiResponse<StudySessionResponse>> getSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid) {
        return ResponseEntity.ok(ApiResponse.ok(
                sessionService.getSession(uuid, principal)));
    }

    // PUT /sessions/{uuid} → aggiorna sessione (solo creatore)
    @PutMapping("/sessions/{uuid}")
    public ResponseEntity<ApiResponse<StudySessionResponse>> updateSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateSessionRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                sessionService.updateSession(principal, uuid, request)));
    }

    // DELETE /sessions/{uuid} → elimina sessione (solo creatore)
    @DeleteMapping("/sessions/{uuid}")
    public ResponseEntity<Void> deleteSession(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid) {
        sessionService.deleteSession(principal, uuid);
        return ResponseEntity.noContent().build();
    }

    // POST /sessions/{uuid}/rsvp → rispondi all'invito (GOING, MAYBE, NOT_GOING)
    @PostMapping("/sessions/{uuid}/rsvp")
    public ResponseEntity<ApiResponse<StudySessionResponse>> rsvp(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid,
            @Valid @RequestBody RsvpRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                sessionService.rsvp(principal, uuid, request)));
    }

    // GET /users/me/sessions/upcoming → calendario personale: sessioni future
    @GetMapping("/users/me/sessions/upcoming")
    public ResponseEntity<ApiResponse<List<StudySessionResponse>>> listUpcomingSessions(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                sessionService.listUpcomingSessions(principal)));
    }
}
