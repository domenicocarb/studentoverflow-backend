package com.studentoverflow.service;

import com.studentoverflow.dto.request.CreateSessionRequest;
import com.studentoverflow.dto.request.RsvpRequest;
import com.studentoverflow.dto.request.UpdateSessionRequest;
import com.studentoverflow.dto.response.PageResponse;
import com.studentoverflow.dto.response.StudySessionResponse;
import com.studentoverflow.entity.*;
import com.studentoverflow.exception.BadRequestException;
import com.studentoverflow.exception.ForbiddenException;
import com.studentoverflow.exception.ResourceNotFoundException;
import com.studentoverflow.repository.GroupMemberRepository;
import com.studentoverflow.repository.SessionParticipantRepository;
import com.studentoverflow.repository.StudySessionRepository;
import com.studentoverflow.repository.UserStatsRepository;
import com.studentoverflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository sessionRepository;
    private final SessionParticipantRepository participantRepository;
    private final GroupMemberRepository memberRepository;
    private final UserStatsRepository statsRepository;
    private final StudyGroupService groupService;
    private final UserService userService;
    private final NotificationService notificationService;

    // ── CRUD Sessione ─────────────────────────────────────────

    @Transactional
    public StudySessionResponse createSession(UserPrincipal principal,
                                              UUID groupUuid,
                                              CreateSessionRequest req) {
        StudyGroup group = groupService.loadGroup(groupUuid);
        User creator = userService.loadUser(principal.getId());

        assertMember(group, creator);

        if (req.getEndTime().isBefore(req.getStartTime())) {
            throw new BadRequestException("La data di fine deve essere dopo la data di inizio");
        }

        StudySession session = StudySession.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .group(group)
                .creator(creator)
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .location(req.getLocation())
                .status(StudySession.SessionStatus.PLANNED)
                .build();
        sessionRepository.save(session);

        // Notifica tutti i membri del gruppo della nuova sessione
        notificationService.notifySessionCreated(group, session, creator);

        return toResponse(session, 0L, null);
    }

    @Transactional(readOnly = true)
    public PageResponse<StudySessionResponse> listGroupSessions(UUID groupUuid,
                                                                 UserPrincipal principal,
                                                                 Pageable pageable) {
        StudyGroup group = groupService.loadGroup(groupUuid);
        User user = userService.loadUser(principal.getId());

        return PageResponse.of(sessionRepository
                .findByGroupOrderByStartTimeAsc(group, pageable)
                .map(s -> toResponse(s, countGoing(s), getMyRsvp(s, user))));
    }

    @Transactional(readOnly = true)
    public StudySessionResponse getSession(UUID uuid, UserPrincipal principal) {
        StudySession session = loadSession(uuid);
        User user = userService.loadUser(principal.getId());
        return toResponse(session, countGoing(session), getMyRsvp(session, user));
    }

    @Transactional
    public StudySessionResponse updateSession(UserPrincipal principal,
                                               UUID uuid,
                                               UpdateSessionRequest req) {
        StudySession session = loadSession(uuid);
        assertCreator(principal, session);

        if (req.getTitle() != null)       session.setTitle(req.getTitle());
        if (req.getDescription() != null) session.setDescription(req.getDescription());
        if (req.getStartTime() != null)   session.setStartTime(req.getStartTime());
        if (req.getEndTime() != null)     session.setEndTime(req.getEndTime());
        if (req.getLocation() != null)    session.setLocation(req.getLocation());
        if (req.getStatus() != null) {
            session.setStatus(StudySession.SessionStatus.valueOf(req.getStatus()));
        }

        sessionRepository.save(session);
        User user = userService.loadUser(principal.getId());
        return toResponse(session, countGoing(session), getMyRsvp(session, user));
    }

    @Transactional
    public void deleteSession(UserPrincipal principal, UUID uuid) {
        StudySession session = loadSession(uuid);
        assertCreator(principal, session);
        sessionRepository.delete(session);
    }

    // ── RSVP ─────────────────────────────────────────────────

    @Transactional
    public StudySessionResponse rsvp(UserPrincipal principal,
                                      UUID sessionUuid,
                                      RsvpRequest req) {
        StudySession session = loadSession(sessionUuid);
        User user = userService.loadUser(principal.getId());
        assertMember(session.getGroup(), user);

        // Crea o aggiorna la risposta esistente (upsert)
        SessionParticipant participant = participantRepository
                .findBySessionAndUser(session, user)
                .orElse(SessionParticipant.builder()
                        .session(session).user(user).build());

        participant.setRsvpStatus(req.getRsvpStatus());
        participantRepository.save(participant);

        // Aggiorna le ore di studio stimate nelle statistiche
        updateSessionStats(user, session, req.getRsvpStatus());

        return toResponse(session, countGoing(session), req.getRsvpStatus().name());
    }

    // Tutte le sessioni future a cui l'utente ha risposto GOING/MAYBE
    @Transactional(readOnly = true)
    public List<StudySessionResponse> listUpcomingSessions(UserPrincipal principal) {
        User user = userService.loadUser(principal.getId());
        return sessionRepository.findUpcomingSessionsForUser(
                user.getId(), Instant.now(), StudySession.SessionStatus.CANCELLED)
                .stream()
                .map(s -> toResponse(s, countGoing(s), getMyRsvp(s, user)))
                .collect(Collectors.toList());
    }

    // ── Helper privati ────────────────────────────────────────

    public StudySession loadSession(UUID uuid) {
        return sessionRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Sessione", "uuid", uuid));
    }

    private void assertCreator(UserPrincipal principal, StudySession session) {
        if (!session.getCreator().getId().equals(principal.getId())) {
            throw new ForbiddenException("Solo il creatore può modificare questa sessione");
        }
    }

    private void assertMember(StudyGroup group, User user) {
        if (!memberRepository.existsByGroupAndUser(group, user)) {
            throw new ForbiddenException("Devi essere membro del gruppo per questa operazione");
        }
    }

    private long countGoing(StudySession session) {
        return session.getParticipants().stream()
                .filter(p -> p.getRsvpStatus() == SessionParticipant.RsvpStatus.GOING)
                .count();
    }

    private String getMyRsvp(StudySession session, User user) {
        return session.getParticipants().stream()
                .filter(p -> p.getUser().getId().equals(user.getId()))
                .findFirst()
                .map(p -> p.getRsvpStatus().name())
                .orElse(null);
    }

    // Aggiunge le ore della sessione alle statistiche quando l'utente risponde GOING
    private void updateSessionStats(User user, StudySession session,
                                     SessionParticipant.RsvpStatus status) {
        statsRepository.findByUser(user).ifPresent(stats -> {
            if (status == SessionParticipant.RsvpStatus.GOING) {
                double hours = (session.getEndTime().getEpochSecond()
                        - session.getStartTime().getEpochSecond()) / 3600.0;
                stats.setStudyHours(stats.getStudyHours() + hours);
                stats.setSessionsCount(stats.getSessionsCount() + 1);
            }
            statsRepository.save(stats);
        });
    }

    private StudySessionResponse toResponse(StudySession s, long goingCount, String myRsvp) {
        return StudySessionResponse.builder()
                .uuid(s.getUuid())
                .title(s.getTitle())
                .description(s.getDescription())
                .groupUuid(s.getGroup().getUuid())
                .groupName(s.getGroup().getName())
                .creatorUuid(s.getCreator().getUuid())
                .creatorFullName(s.getCreator().getFullName())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .location(s.getLocation())
                .status(s.getStatus().name())
                .goingCount(goingCount)
                .myRsvp(myRsvp)
                .createdAt(s.getCreatedAt())
                .build();
    }
}
