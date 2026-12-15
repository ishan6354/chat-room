package com.stranger.chatapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;





// Implements Spring's WebSocketMessageBrokerConfigurer interface.
// This allows us to customize Spring's WebSocket/STOMP messaging setup.
//
// Spring calls the overridden configuration methods during application
// startup to register endpoints, configure message destinations,
// and register interceptors.
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final String[] allowedOrigins;
    private final WebSocketAuthInterceptor authInterceptor;

    public WebSocketConfig(
            @Value("${chatapp.websocket.allow-origins}")
            String allowedOrigins, WebSocketAuthInterceptor authInterceptor) {
        this.allowedOrigins = allowedOrigins.split(",");
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        // Register "/ws" as the WebSocket connection endpoint.
        //
        // When the frontend wants to establish a WebSocket connection,
        // it connects to:
        //
        // ws://localhost:8080/ws
        //
        // The browser initially sends an HTTP request to this endpoint
        // asking the server to upgrade the connection from HTTP to WebSocket.
        //
        // Spring recognizes this endpoint because we registered it here.
        registry.addEndpoint("/ws")

                // Specify which frontend origins are allowed to establish
                // a WebSocket connection with this backend.
                //
                // "allowedOrigins" comes from application.yaml:
                // chatapp.websocket.allow-origins
                //
                // This checks the browser's Origin header.
                .setAllowedOrigins(allowedOrigins);
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        // APPLICATION DESTINATION PREFIX
        //
        // Any message sent by the frontend to a destination
        // starting with "/app" is routed to our backend application.
        //
        // For example, the frontend sends a message to:
        // /app/chat.sendMessage
        //
        // Spring removes the "/app" prefix and looks for a matching
        // @MessageMapping("/chat.sendMessage") method in our controllers.
        //
        // This is how frontend messages reach our backend code.
        registry.setApplicationDestinationPrefixes("/app");


        // USER DESTINATION PREFIX
        //
        // This enables destinations specific to individual users.
        //
        // For example, a frontend can subscribe to:
        // /user/queue/events
        //
        // The "/user" prefix tells Spring that this is a user-specific
        // destination, rather than a general topic or queue.
        //
        // When our backend calls:
        //
        // simpMessagingTemplate.convertAndSendToUser(
        //     userId,
        //     "/queue/events",
        //     event
        // );
        //
        // Spring uses the authenticated user's Principal to find
        // the WebSocket session(s) belonging to that user and
        // deliver the event to the appropriate destination.
        //
        // This is why WebSocketAuthInterceptor sets the Principal
        // using accessor.setUser(principal).
        registry.setUserDestinationPrefix("/user");


        // ENABLE SPRING'S BUILT-IN SIMPLE MESSAGE BROKER
        //
        // The broker handles messages sent to destinations
        // starting with "/queue" or "/topic".
        //
        // "/queue":
        // Commonly used for messages intended for particular
        // subscribers, such as private messages or notifications.
        //
        // "/topic":
        // Commonly used for messages that multiple subscribers
        // should receive, such as group updates or announcements.
        //
        // IMPORTANT:
        // This is Spring's in-memory broker, not Redis.
        // It handles WebSocket message delivery within this
        // particular backend instance.
        registry.enableSimpleBroker(
                "/queue",
                "/topic"
        );

    }

    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration
    ) {

        // Configure the channel through which messages travel
        // FROM the frontend TO our Spring Boot backend.
        //
        // Examples of incoming STOMP messages:
        // 1. CONNECT  - Client wants to establish a STOMP session.
        // 2. SEND     - Client wants to send a message to the backend.
        // 3. SUBSCRIBE - Client wants to subscribe to a destination.
        //
        // Register our WebSocketAuthInterceptor with this channel.
        //
        // This tells Spring to pass incoming STOMP messages
        // through our interceptor before processing them.
        //
        // Spring will invoke the interceptor's preSend() method.
        //
        // Inside preSend(), our interceptor checks whether the
        // incoming message is a CONNECT message.
        // If it is, it extracts and validates the JWT and attaches
        // the authenticated user's Principal to the STOMP session.
        registration.interceptors(authInterceptor);
    }

}

