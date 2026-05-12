package com.studentoverflow.service;

import com.studentoverflow.dto.response.NotificationResponse;
import com.studentoverflow.dto.response.PageResponse;
import com.studentoverflow.entity.*;
import com.studentoverflow.exception.ForbiddenException;
import com.studentoverflow.exception.ResourceNotFoundException;
import com.studentoverflow.repository.GroupMemberRepository;
import com.studentoverflow.repository.NotificationRepository;
import com.studentoverflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final GroupMemberRepository memberRepository;
    private final WebSocketNotificationService wsService;

    // ── Lista e lettura ───────────────────────────────────────

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> listNotifications(UserPrincipal principal,
                                                                 User user,
                                                                 Pageable pageable) {
        return PageResponse.of(notificationRepository
                .findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::toResponse));
    }

    @Transactional
    public void markAsRead(UserPrincipal principal, User user, UUID notifUuid) {
        Notification notif = notificationRepository.findByUuid(notifUuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notifica", "uuid", notifUuid));

        // Un utente può segnare come lette solo le proprie notifiche
        if (!notif.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("Non puoi modificare le notifiche di altri utenti");
        }

        notif.setRead(true);
        notificationRepository.save(notif);
    }

    @Transactional
    public void markAllAsRead(User user) {
        notificationRepository.markAllAsReadForUser(user);
    }

    // ── Creazione automatica notifiche ────────────────────────

    // Chiamato quando un membro si iscrive a un gruppo:
    // notifica il proprietario del gruppo
    @Transactional
    public void notifyMemberJoined(StudyGroup group, User newMember) {
        String msg = newMember.getFullName() + " si è iscritto al gruppo \"" + group.getName() + "\"";
        Notification notif = createAndSave(
                group.getOwner(),
                Notification.NotificationType.MEMBER_JOINED,
                msg,
                group.getUuid().toString());

        wsService.sendToUser(group.getOwner().getEmail(), toResponse(notif));
    }

    // Chiamato quando viene creata una sessione:
    // notifica tutti i membri del gruppo tranne il creatore
    @Transactional
    public void notifySessionCreated(StudyGroup group, StudySession session, User creator) {
        String msg = "Nuova sessione nel gruppo \"" + group.getName() + "\": " + session.getTitle();

        memberRepository.findByGroup(group, Pageable.unpaged()).forEach(member -> {
            User recipient = member.getUser();
            if (!recipient.getId().equals(creator.getId())) {
                Notification notif = createAndSave(
                        recipient,
                        Notification.NotificationType.SESSION_CREATED,
                        msg,
                        session.getUuid().toString());
                wsService.sendToUser(recipient.getEmail(), toResponse(notif));
            }
        });
    }

    // Chiamato dallo scheduler per i reminder (es. 30 minuti prima dell'inizio)
    @Transactional
    public void notifySessionReminder(StudySession session) {
        String msg = "Reminder: la sessione \"" + session.getTitle()
                + "\" inizia tra poco";

        session.getParticipants().stream()
                .filter(p -> p.getRsvpStatus() == SessionParticipant.RsvpStatus.GOING
                          || p.getRsvpStatus() == SessionParticipant.RsvpStatus.MAYBE)
                .forEach(p -> {
                    Notification notif = createAndSave(
                            p.getUser(),
                            Notification.NotificationType.SESSION_REMINDER,
                            msg,
                            session.getUuid().toString());
                    wsService.sendToUser(p.getUser().getEmail(), toResponse(notif));
                });
    }

    // Chiamato dal NotificationController quando il microservizio Node.js
    // segnala che un utente è stato menzionato in chat
    @Transactional
    public void createMentionNotification(User target, String message, String referenceId) {
        Notification notif = createAndSave(
                target,
                Notification.NotificationType.MSG_MENTION,
                message,
                referenceId);
        wsService.sendToUser(target.getEmail(), toResponse(notif));
    }

    // ── Helper privati ────────────────────────────────────────

    private Notification createAndSave(User recipient,
                                        Notification.NotificationType type,
                                        String message,
                                        String referenceId) {
        return notificationRepository.save(Notification.builder()
                .user(recipient)
                .type(type)
                .message(message)
                .referenceId(referenceId)
                .build());
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .uuid(n.getUuid())
                .type(n.getType().name())
                .message(n.getMessage())
                .referenceId(n.getReferenceId())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
