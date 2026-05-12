package com.studentoverflow.security.oauth2;

import com.studentoverflow.repository.UserRepository;
import com.studentoverflow.security.UserPrincipal;
import com.studentoverflow.security.jwt.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

// Eseguito dopo un login Google riuscito; redirige il browser al frontend
// con i token JWT come query parameter
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;

    @Value("${app.oauth2.authorized-redirect-uris}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        String email = ((UserPrincipal) authentication.getPrincipal()).getEmail();
        String fullName = userRepository.findByEmail(email)
                .map(u -> u.getFullName())
                .orElse(null);

        String accessToken  = jwtTokenProvider.generateAccessToken(email, fullName);
        String refreshToken = jwtTokenProvider.generateRefreshToken(email);

        // Costruisce l'URL di redirect con i token come parametri:
        // http://localhost:3000/oauth2/redirect?accessToken=...&refreshToken=...
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken)
                .build().toUriString();

        log.debug("OAuth2 login riuscito per: {}; redirect verso frontend", email);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
