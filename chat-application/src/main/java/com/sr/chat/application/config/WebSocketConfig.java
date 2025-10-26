package com.sr.chat.application.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configures the Spring WebSocket and STOMP message broker.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /**
     * Registers the WebSocket endpoint for client connections.
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // The endpoint the client connects to. SockJS is used for fallback options.
        registry.addEndpoint("/ws").withSockJS();
    }

    /**
     * Configures the message broker for handling destinations.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Prefix for STOMP messages going from the server to the client (subscriptions).
        // /user is for private/one-to-one messaging, mapped via convertAndSendToUser.
        registry.enableSimpleBroker("/queue", "/topic", "/user");

        // Prefix for STOMP messages going from the client to the server (controller methods).
        registry.setApplicationDestinationPrefixes("/app");

        // Use the user's username as the destination for one-to-one messages.
        registry.setUserDestinationPrefix("/user");
    }
}
