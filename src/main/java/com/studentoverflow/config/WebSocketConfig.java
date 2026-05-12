package com.studentoverflow.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

// Configura STOMP su WebSocket per il push real-time delle notifiche
// I client si connettono a /ws e si iscrivono a /user/queue/notifications
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Broker in-memory: gestisce le sottoscrizioni utente
        // /user = destinazioni personali (unicast a un singolo utente)
        // /topic = destinazioni broadcast (non usate qui ma disponibili)
        registry.enableSimpleBroker("/user", "/topic");

        // Prefisso per i messaggi inviati dal client verso i controller @MessageMapping
        registry.setApplicationDestinationPrefixes("/app");

        // Prefisso per le destinazioni unicast: /user/{userId}/queue/...
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint WebSocket con fallback SockJS per browser che non supportano WS
        registry.addEndpoint("/ws")
                .setAllowedOrigins(allowedOrigins.split(","))
                .withSockJS();
    }
}
