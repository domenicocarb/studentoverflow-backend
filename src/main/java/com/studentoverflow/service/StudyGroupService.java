package com.studentoverflow.service;

import com.studentoverflow.dto.request.CreateGroupRequest;
import com.studentoverflow.dto.request.UpdateGroupRequest;
import com.studentoverflow.dto.response.GroupMemberResponse;
import com.studentoverflow.dto.response.PageResponse;
import com.studentoverflow.dto.response.StudyGroupResponse;
import com.studentoverflow.entity.*;
import com.studentoverflow.exception.BadRequestException;
import com.studentoverflow.exception.ConflictException;
import com.studentoverflow.exception.ForbiddenException;
import com.studentoverflow.exception.ResourceNotFoundException;
import com.studentoverflow.repository.GroupMemberRepository;
import com.studentoverflow.repository.StudyGroupRepository;
import com.studentoverflow.repository.UserStatsRepository;
import com.studentoverflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudyGroupService {

    private final StudyGroupRepository groupRepository;
    private final GroupMemberRepository memberRepository;
    private final UserStatsRepository statsRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    // ── CRUD Gruppo ───────────────────────────────────────────

    @Transactional
    public StudyGroupResponse createGroup(UserPrincipal principal, CreateGroupRequest req) {
        User owner = userService.loadUser(principal.getId());

        StudyGroup group = StudyGroup.builder()
                .name(req.getName())
                .description(req.getDescription())
                .subject(req.getSubject())
                .maxMembers(req.getMaxMembers())
                .isPublic(req.isPublic())
                .owner(owner)
                .build();
        groupRepository.save(group);

        // Il creatore diventa automaticamente il primo membro
        memberRepository.save(GroupMember.builder()
                .group(group).user(owner)
                .role(GroupMember.MemberRole.MODERATOR)
                .build());

        // Aggiorna il contatore gruppi dell'utente
        incrementGroupsCount(owner);

        return toResponse(group, 1L, null);
    }

    @Transactional(readOnly = true)
    public PageResponse<StudyGroupResponse> listPublicGroups(String subject, Pageable pageable) {
        Page<StudyGroup> page = groupRepository.findPublicGroups(subject, pageable);
        return PageResponse.of(page.map(g -> toResponse(g,
                memberRepository.countByGroup(g), null)));
    }

    @Transactional(readOnly = true)
    public StudyGroupResponse getGroup(UUID uuid) {
        StudyGroup group = loadGroup(uuid);
        return toResponse(group, memberRepository.countByGroup(group), null);
    }

    @Transactional
    public StudyGroupResponse updateGroup(UserPrincipal principal, UUID uuid,
                                          UpdateGroupRequest req) {
        StudyGroup group = loadGroup(uuid);
        assertOwner(principal, group);

        if (req.getName() != null)        group.setName(req.getName());
        if (req.getDescription() != null) group.setDescription(req.getDescription());
        if (req.getSubject() != null)     group.setSubject(req.getSubject());
        if (req.getMaxMembers() != null)  group.setMaxMembers(req.getMaxMembers());
        if (req.getIsPublic() != null)    group.setPublic(req.getIsPublic());

        groupRepository.save(group);
        return toResponse(group, memberRepository.countByGroup(group), null);
    }

    @Transactional
    public void deleteGroup(UserPrincipal principal, UUID uuid) {
        StudyGroup group = loadGroup(uuid);
        assertOwner(principal, group);
        groupRepository.delete(group);
    }

    // ── Iscrizione / Abbandono ────────────────────────────────

    @Transactional
    public void joinGroup(UserPrincipal principal, UUID uuid) {
        StudyGroup group = loadGroup(uuid);
        User user = userService.loadUser(principal.getId());

        if (memberRepository.existsByGroupAndUser(group, user)) {
            throw new ConflictException("Sei già membro di questo gruppo");
        }

        // Controlla se il gruppo ha raggiunto il limite (0 = illimitato)
        if (group.getMaxMembers() > 0) {
            long currentCount = memberRepository.countByGroup(group);
            if (currentCount >= group.getMaxMembers()) {
                throw new BadRequestException("Il gruppo ha raggiunto il limite di membri");
            }
        }

        memberRepository.save(GroupMember.builder()
                .group(group).user(user)
                .role(GroupMember.MemberRole.MEMBER)
                .build());

        incrementGroupsCount(user);

        // Notifica il proprietario del gruppo che un nuovo membro si è iscritto
        notificationService.notifyMemberJoined(group, user);
    }

    @Transactional
    public void leaveGroup(UserPrincipal principal, UUID uuid) {
        StudyGroup group = loadGroup(uuid);
        User user = userService.loadUser(principal.getId());

        // Il proprietario non può abbandonare il suo gruppo (deve eliminarlo)
        if (group.getOwner().getId().equals(user.getId())) {
            throw new BadRequestException(
                    "Il proprietario non può abbandonare il gruppo; usare l'eliminazione");
        }

        GroupMember member = memberRepository.findByGroupAndUser(group, user)
                .orElseThrow(() -> new BadRequestException("Non sei membro di questo gruppo"));

        memberRepository.delete(member);
        decrementGroupsCount(user);
    }

    // ── Membri ────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public PageResponse<GroupMemberResponse> listMembers(UUID uuid, Pageable pageable) {
        StudyGroup group = loadGroup(uuid);
        return PageResponse.of(memberRepository.findByGroup(group, pageable)
                .map(this::toMemberResponse));
    }

    @Transactional
    public void removeMember(UserPrincipal principal, UUID groupUuid, UUID memberUuid) {
        StudyGroup group = loadGroup(groupUuid);
        User requester = userService.loadUser(principal.getId());

        // Verifica che il richiedente abbia il permesso di rimuovere (owner o moderatore)
        GroupMember requesterMembership = memberRepository.findByGroupAndUser(group, requester)
                .orElseThrow(() -> new ForbiddenException("Non sei membro del gruppo"));

        boolean isOwner     = group.getOwner().getId().equals(requester.getId());
        boolean isModerator = requesterMembership.getRole() == GroupMember.MemberRole.MODERATOR;
        if (!isOwner && !isModerator) {
            throw new ForbiddenException("Solo owner o moderatori possono rimuovere membri");
        }

        // Trova l'utente da rimuovere tramite UUID e poi il suo record di membership
        User target = userService.loadUserByUuid(memberUuid);
        GroupMember membership = memberRepository.findByGroupAndUser(group, target)
                .orElseThrow(() -> new ResourceNotFoundException("Membro non trovato nel gruppo"));

        memberRepository.delete(membership);
        decrementGroupsCount(target);
    }

    // Lista dei gruppi a cui l'utente è iscritto
    @Transactional(readOnly = true)
    public PageResponse<StudyGroupResponse> listMyGroups(UserPrincipal principal, Pageable pageable) {
        Page<StudyGroup> page = groupRepository.findGroupsByUserId(principal.getId(), pageable);
        return PageResponse.of(page.map(g -> toResponse(g,
                memberRepository.countByGroup(g), null)));
    }

    // ── Helper privati ────────────────────────────────────────

    public StudyGroup loadGroup(UUID uuid) {
        return groupRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Gruppo", "uuid", uuid));
    }

    private void assertOwner(UserPrincipal principal, StudyGroup group) {
        if (!group.getOwner().getId().equals(principal.getId())) {
            throw new ForbiddenException("Solo il proprietario può eseguire questa operazione");
        }
    }

    private void incrementGroupsCount(User user) {
        statsRepository.findByUser(user).ifPresent(s -> {
            s.setGroupsCount(s.getGroupsCount() + 1);
            statsRepository.save(s);
        });
    }

    private void decrementGroupsCount(User user) {
        statsRepository.findByUser(user).ifPresent(s -> {
            s.setGroupsCount(Math.max(0, s.getGroupsCount() - 1));
            statsRepository.save(s);
        });
    }

    private StudyGroupResponse toResponse(StudyGroup g, long memberCount, String ignored) {
        return StudyGroupResponse.builder()
                .uuid(g.getUuid())
                .name(g.getName())
                .description(g.getDescription())
                .subject(g.getSubject())
                .maxMembers(g.getMaxMembers())
                .isPublic(g.isPublic())
                .memberCount(memberCount)
                .ownerUuid(g.getOwner().getUuid())
                .ownerFullName(g.getOwner().getFullName())
                .createdAt(g.getCreatedAt())
                .build();
    }

    private GroupMemberResponse toMemberResponse(GroupMember m) {
        return GroupMemberResponse.builder()
                .userUuid(m.getUser().getUuid())
                .fullName(m.getUser().getFullName())
                .avatarUrl(m.getUser().getAvatarUrl())
                .role(m.getRole().name())
                .joinedAt(m.getJoinedAt())
                .build();
    }
}
