package com.studentoverflow.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

// @Slf4j: Lombok genera automaticamente il logger (log.info, log.warn, ecc.)
// @Component: Spring registra questa classe come bean gestito dal container
@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessTokenExpirationMs;
    private final long refreshTokenExpirationMs;

    // @Value legge i valori da application.properties
    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration-ms}") long accessExp,
            @Value("${app.jwt.refresh-token-expiration-ms}") long refreshExp) {

        // Converte la stringa Base64 in una chiave crittografica HMAC-SHA256
        this.secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.accessTokenExpirationMs  = accessExp;
        this.refreshTokenExpirationMs = refreshExp;
    }

    // ── Generazione token ─────────────────────────────────────

    // Genera access token partendo dall'oggetto Authentication di Spring Security
    public String generateAccessToken(Authentication authentication) {
        String email = ((UserDetails) authentication.getPrincipal()).getUsername();
        return buildToken(email, null, accessTokenExpirationMs, "access");
    }

    public String generateAccessToken(String email) {
        return buildToken(email, null, accessTokenExpirationMs, "access");
    }

    // Overload con fullName: aggiunge il claim "name" usato dal chat service come senderName
    public String generateAccessToken(String email, String fullName) {
        return buildToken(email, fullName, accessTokenExpirationMs, "access");
    }

    public String generateRefreshToken(String email) {
        return buildToken(email, null, refreshTokenExpirationMs, "refresh");
    }

    private String buildToken(String subject, String fullName, long expirationMs, String type) {
        Date now = new Date();
        var builder = Jwts.builder()
                .subject(subject)
                .claim("type", type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(secretKey);
        if (fullName != null) builder.claim("name", fullName);
        return builder.compact();
    }

    // ── Lettura e validazione ─────────────────────────────────

    // Estrae l'email dal token (il campo "subject")
    public String getEmailFromToken(String token) {
        return parseClaims(token).getSubject();
    }

    // Valida il token: restituisce true se è integro e non scaduto
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token scaduto: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("Token non supportato: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Token malformato: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("Firma non valida: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("Token vuoto: {}", e.getMessage());
        }
        return false;
    }

    // Controlla se il token è di tipo "refresh" (e non "access")
    public boolean isRefreshToken(String token) {
        return "refresh".equals(parseClaims(token).get("type", String.class));
    }

    // Analizza il token e restituisce i claims (il payload)
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)   // verifica la firma
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
