package com.studentoverflow.service;

import com.studentoverflow.dto.request.UpdateProfileRequest;
import com.studentoverflow.dto.response.UserResponse;
import com.studentoverflow.dto.response.UserStatsResponse;
import com.studentoverflow.entity.User;
import com.studentoverflow.entity.UserStats;
import com.studentoverflow.exception.ResourceNotFoundException;
import com.studentoverflow.repository.UserRepository;
import com.studentoverflow.repository.UserStatsRepository;
import com.studentoverflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserStatsRepository userStatsRepository;

    // Carica l'utente dal DB a partire dal principal iniettato dal filtro JWT
    @Transactional(readOnly = true)
    public UserResponse getMe(UserPrincipal principal) {
        User user = loadUser(principal.getId());
        return toUserResponse(user);
    }

    // Aggiorna solo i campi non nulli della request
    @Transactional
    public UserResponse updateProfile(UserPrincipal principal, UpdateProfileRequest request) {
        User user = loadUser(principal.getId());

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());

        return toUserResponse(userRepository.save(user));
    }

    // Statistiche personali (gruppi, sessioni, messaggi, ore)
    @Transactional(readOnly = true)
    public UserStatsResponse getStats(UserPrincipal principal) {
        User user = loadUser(principal.getId());
        UserStats stats = userStatsRepository.findByUser(user)
                .orElse(UserStats.builder().user(user).build());

        return UserStatsResponse.builder()
                .groupsCount(stats.getGroupsCount())
                .sessionsCount(stats.getSessionsCount())
                .messagesCount(stats.getMessagesCount())
                .studyHours(stats.getStudyHours())
                .build();
    }

    // ── Helper ────────────────────────────────────────────────

    public User loadUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utente", "id", id));
    }

    public User loadUserByUuid(UUID uuid) {
        return userRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Utente", "uuid", uuid));
    }

    private UserResponse toUserResponse(User u) {
        return UserResponse.builder()
                .uuid(u.getUuid())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .avatarUrl(u.getAvatarUrl())
                .role(u.getRole().name())
                .provider(u.getProvider().name())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
