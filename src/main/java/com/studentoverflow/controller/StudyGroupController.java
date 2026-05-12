package com.studentoverflow.controller;

import com.studentoverflow.dto.request.CreateGroupRequest;
import com.studentoverflow.dto.request.UpdateGroupRequest;
import com.studentoverflow.dto.response.*;
import com.studentoverflow.security.UserPrincipal;
import com.studentoverflow.service.StudyGroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// Endpoint per la gestione dei gruppi di studio
// GET /groups è pubblico; tutti gli altri richiedono autenticazione
@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class StudyGroupController {

    private final StudyGroupService groupService;

    // GET /groups?subject=Matematica&page=0&size=10 → lista pubblica con filtro opzionale
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<StudyGroupResponse>>> listPublicGroups(
            @RequestParam(required = false) String subject,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                groupService.listPublicGroups(subject, pageable)));
    }

    // GET /groups/mine → gruppi a cui l'utente è iscritto
    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<PageResponse<StudyGroupResponse>>> listMyGroups(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                groupService.listMyGroups(principal, pageable)));
    }

    // POST /groups → crea un nuovo gruppo
    @PostMapping
    public ResponseEntity<ApiResponse<StudyGroupResponse>> createGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateGroupRequest request) {
        StudyGroupResponse group = groupService.createGroup(principal, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(group));
    }

    // GET /groups/{uuid} → dettaglio di un gruppo
    @GetMapping("/{uuid}")
    public ResponseEntity<ApiResponse<StudyGroupResponse>> getGroup(
            @PathVariable UUID uuid) {
        return ResponseEntity.ok(ApiResponse.ok(groupService.getGroup(uuid)));
    }

    // PUT /groups/{uuid} → aggiorna il gruppo (solo owner)
    @PutMapping("/{uuid}")
    public ResponseEntity<ApiResponse<StudyGroupResponse>> updateGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid,
            @Valid @RequestBody UpdateGroupRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(
                groupService.updateGroup(principal, uuid, request)));
    }

    // DELETE /groups/{uuid} → elimina il gruppo (solo owner)
    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid) {
        groupService.deleteGroup(principal, uuid);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    // POST /groups/{uuid}/join → iscriviti al gruppo
    @PostMapping("/{uuid}/join")
    public ResponseEntity<ApiResponse<Void>> joinGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid) {
        groupService.joinGroup(principal, uuid);
        return ResponseEntity.ok(ApiResponse.ok("Iscrizione al gruppo completata"));
    }

    // DELETE /groups/{uuid}/leave → abbandona il gruppo
    @DeleteMapping("/{uuid}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveGroup(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID uuid) {
        groupService.leaveGroup(principal, uuid);
        return ResponseEntity.ok(ApiResponse.ok("Hai abbandonato il gruppo"));
    }

    // GET /groups/{uuid}/members?page=0&size=20 → lista paginata dei membri
    @GetMapping("/{uuid}/members")
    public ResponseEntity<ApiResponse<PageResponse<GroupMemberResponse>>> listMembers(
            @PathVariable UUID uuid,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.ok(
                groupService.listMembers(uuid, pageable)));
    }

    // DELETE /groups/{groupUuid}/members/{memberUuid} → rimuovi membro (owner/moderatore)
    @DeleteMapping("/{groupUuid}/members/{memberUuid}")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable UUID groupUuid,
            @PathVariable UUID memberUuid) {
        groupService.removeMember(principal, groupUuid, memberUuid);
        return ResponseEntity.ok(ApiResponse.ok("Membro rimosso dal gruppo"));
    }
}
