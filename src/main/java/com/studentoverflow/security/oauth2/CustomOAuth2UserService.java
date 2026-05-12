package com.studentoverflow.security.oauth2;

import com.studentoverflow.entity.User;
import com.studentoverflow.repository.UserRepository;
import com.studentoverflow.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Eseguito dopo che Google ha autenticato l'utente e restituito i suoi dati
// Implementa la logica di "upsert": crea l'utente se non esiste, lo aggiorna altrimenti
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // Carica gli attributi restituiti da Google (email, name, picture, sub)
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email    = oAuth2User.getAttribute("email");
        String name     = oAuth2User.getAttribute("name");
        String picture  = oAuth2User.getAttribute("picture");
        String googleId = oAuth2User.getAttribute("sub"); // ID univoco Google

        // Cerca l'utente per email o per provider+providerId
        User user = userRepository.findByEmail(email)
                .map(existing -> updateExistingUser(existing, name, picture))
                .orElseGet(() -> createNewUser(email, name, picture, googleId));

        // fromOAuth2 propaga gli attributi Google al principal (necessario per OAuth2User)
        return UserPrincipal.fromOAuth2(user, oAuth2User.getAttributes());
    }

    // Aggiorna nome e avatar ad ogni login con Google (possono cambiare)
    private User updateExistingUser(User user, String name, String picture) {
        user.setFullName(name);
        user.setAvatarUrl(picture);
        return userRepository.save(user);
    }

    // Prima registrazione con Google: crea l'utente con provider GOOGLE
    private User createNewUser(String email, String name, String picture, String googleId) {
        User newUser = User.builder()
                .email(email)
                .fullName(name)
                .avatarUrl(picture)
                .provider(User.AuthProvider.GOOGLE)
                .providerId(googleId)
                .role(User.Role.STUDENT)
                .build();
        return userRepository.save(newUser);
    }
}
