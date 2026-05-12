package com.studentoverflow.security;

import com.studentoverflow.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// Implementa sia UserDetails (login classico) che OAuth2User (login Google)
// così può essere usato come principal in entrambi i flussi di autenticazione
@Getter
public class UserPrincipal implements UserDetails, OAuth2User {

    // ID interno (non esposto nelle API)
    private final Long id;
    private final String email;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    // Attributi OAuth2 restituiti da Google (email, name, picture, sub)
    // Vuoti nel login classico; valorizzati nel flusso OAuth2
    private Map<String, Object> attributes = Collections.emptyMap();

    private UserPrincipal(User user) {
        this.id       = user.getId();
        this.email    = user.getEmail();
        this.password = user.getPasswordHash();
        // Il ruolo Spring Security richiede il prefisso "ROLE_"
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    // Factory method per login classico (email + password)
    public static UserPrincipal from(User user) {
        return new UserPrincipal(user);
    }

    // Factory method per login OAuth2: include gli attributi restituiti da Google
    public static UserPrincipal fromOAuth2(User user, Map<String, Object> oauthAttributes) {
        UserPrincipal principal = new UserPrincipal(user);
        principal.attributes = oauthAttributes;
        return principal;
    }

    // Spring Security usa l'email come username identificativo
    @Override
    public String getUsername() { return email; }

    // OAuth2User.getName() deve restituire un identificatore univoco;
    // usiamo l'email che è già unica nel sistema
    @Override
    public String getName() { return email; }

    // Account sempre abilitato; in futuro si può aggiungere un campo "enabled"
    @Override public boolean isAccountNonExpired()    { return true; }
    @Override public boolean isAccountNonLocked()     { return true; }
    @Override public boolean isCredentialsNonExpired(){ return true; }
    @Override public boolean isEnabled()              { return true; }
}
