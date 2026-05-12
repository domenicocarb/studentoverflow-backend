package com.studentoverflow.config;

import com.studentoverflow.security.CustomUserDetailsService;
import com.studentoverflow.security.JwtAuthenticationFilter;
import com.studentoverflow.security.oauth2.CustomOAuth2UserService;
import com.studentoverflow.security.oauth2.OAuth2AuthenticationFailureHandler;
import com.studentoverflow.security.oauth2.OAuth2AuthenticationSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Configurazione principale di Spring Security:
// - sessione STATELESS (JWT, nessun HttpSession)
// - CORS per il frontend React
// - regole di accesso per endpoint pubblici e protetti
// - integrazione OAuth2 Google
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // abilita @PreAuthorize nei controller
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomUserDetailsService userDetailsService;
    private final CustomOAuth2UserService oAuth2UserService;
    private final OAuth2AuthenticationSuccessHandler oAuth2SuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2FailureHandler;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    // BCrypt con strength 12 (buon compromesso sicurezza/performance)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // Provider che usa CustomUserDetailsService + BCrypt per l'autenticazione classica
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // AuthenticationManager: usato da AuthService per autenticare email+password
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    // Catena principale di filtri di sicurezza
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disabilita CSRF: non serve con JWT stateless
            .csrf(AbstractHttpConfigurer::disable)

            // Disabilita form login e HTTP basic: questa è una REST API pura
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)

            // Configura CORS con le regole definite nel bean sotto
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Nessuna sessione HTTP: ogni richiesta è autenticata tramite JWT
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // ── Regole di autorizzazione ──────────────────────────────
            .authorizeHttpRequests(auth -> auth
                // Endpoint pubblici: registrazione, login, refresh, OAuth2
                .requestMatchers(HttpMethod.POST,
                        "/auth/register", "/auth/login", "/auth/refresh").permitAll()
                .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                // Lista gruppi pubblici accessibile senza autenticazione
                .requestMatchers(HttpMethod.GET, "/groups").permitAll()
                // Endpoint WebSocket per le notifiche
                .requestMatchers("/ws/**").permitAll()
                // Tutto il resto richiede autenticazione
                .anyRequest().authenticated()
            )

            // ── Gestione errori: restituisce JSON invece di redirect HTML ─
            // Senza questo, Spring Security reindirizza a /login (302) per le
            // richieste non autenticate, che è il comportamento da browser web.
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, e) -> {
                    response.setStatus(401);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter()
                            .write("{\"success\":false,\"message\":\"Non autenticato\"}");
                })
                .accessDeniedHandler((request, response, e) -> {
                    response.setStatus(403);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter()
                            .write("{\"success\":false,\"message\":\"Accesso negato\"}");
                })
            )

            // ── OAuth2 login con Google ────────────────────────────────
            .oauth2Login(oauth2 -> oauth2
                .userInfoEndpoint(info -> info.userService(oAuth2UserService))
                .successHandler(oAuth2SuccessHandler)
                .failureHandler(oAuth2FailureHandler)
            )

            // Inserisce il filtro JWT prima del filtro di autenticazione standard
            .addFilterBefore(jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class)

            .authenticationProvider(authenticationProvider());

        return http.build();
    }

    // Configurazione CORS: consente le richieste dal frontend React
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(allowedOrigins.split(",")));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true); // necessario per i cookie di sessione WebSocket

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // applica a tutti i path
        return source;
    }
}
