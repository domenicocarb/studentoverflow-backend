package com.studentoverflow.service;

import com.studentoverflow.dto.request.LoginRequest;
import com.studentoverflow.dto.request.RefreshTokenRequest;
import com.studentoverflow.dto.request.RegisterRequest;
import com.studentoverflow.dto.response.AuthResponse;
import com.studentoverflow.entity.User;
import com.studentoverflow.entity.UserStats;
import com.studentoverflow.exception.BadRequestException;
import com.studentoverflow.exception.ConflictException;
import com.studentoverflow.repository.UserRepository;
import com.studentoverflow.repository.UserStatsRepository;
import com.studentoverflow.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserStatsRepository userStatsRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    // ── Registrazione ─────────────────────────────────────────

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Verifica che l'email non sia già usata da un altro account
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email già registrata: " + request.getEmail());
        }

        // Crea l'utente con password cifrata da BCrypt
        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .provider(User.AuthProvider.LOCAL)
                .role(User.Role.STUDENT)
                .build();
        userRepository.save(user);

        // Crea il record statistiche vuoto associato all'utente
        userStatsRepository.save(UserStats.builder().user(user).build());

        // Dopo la registrazione l'utente risulta subito autenticato
        return buildAuthResponse(user.getEmail());
    }

    // ── Login ─────────────────────────────────────────────────

    // AuthenticationManager verifica le credenziali tramite CustomUserDetailsService + BCrypt
    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        String email = auth.getName();
        return buildAuthResponse(email);
    }

    // ── Refresh ───────────────────────────────────────────────

    // Valida il refresh token e ne emette uno nuovo insieme a un nuovo access token
    public AuthResponse refresh(RefreshTokenRequest request) {
        String token = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(token)) {
            throw new BadRequestException("Refresh token non valido o scaduto");
        }
        if (!jwtTokenProvider.isRefreshToken(token)) {
            throw new BadRequestException("Il token fornito non è un refresh token");
        }

        String email = jwtTokenProvider.getEmailFromToken(token);
        return buildAuthResponse(email);
    }

    // ── Helper privato ────────────────────────────────────────

    // Genera la coppia access + refresh token; include fullName nel JWT per il chat service
    private AuthResponse buildAuthResponse(String email) {
        String fullName = userRepository.findByEmail(email)
                .map(User::getFullName)
                .orElse(null);
        return AuthResponse.builder()
                .accessToken(jwtTokenProvider.generateAccessToken(email, fullName))
                .refreshToken(jwtTokenProvider.generateRefreshToken(email))
                .build();
    }
}
