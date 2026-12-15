package com.stranger.chatapp.config;

import com.stranger.chatapp.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtService jwtService;

    @Override
    public Message<?> preSend(
            @NonNull Message<?> message,
            @NonNull MessageChannel channel
    ) {

        // STEP 1: EXTRACT STOMP HEADERS FROM THE INCOMING MESSAGE
        //
        // 'message' is an incoming message sent by the frontend
        // through the WebSocket connection.
        //
        // It could be a STOMP CONNECT, SEND, SUBSCRIBE, etc.
        //
        // MessageHeaderAccessor.getAccessor() retrieves the header
        // accessor associated with this message.
        //
        // StompHeaderAccessor.class tells Spring that we specifically
        // want to access STOMP-related headers.
        //
        // We need this accessor to read the STOMP command and headers,
        // such as the Authorization header.
        var accessor = MessageHeaderAccessor.getAccessor(
                message,
                StompHeaderAccessor.class
        );


        // STEP 2: CHECK WHETHER THIS IS A STOMP CONNECT MESSAGE
        //
        // accessor == null:
        // We couldn't obtain a STOMP header accessor.
        //
        // accessor.getCommand() != StompCommand.CONNECT:
        // The incoming message is not a CONNECT message.
        //
        // We only authenticate when the client establishes its STOMP
        // session. We don't repeat JWT authentication for every
        // subsequent SEND or SUBSCRIBE message.
        //
        // Return the original message so Spring can continue processing it.
        if (accessor == null
                || accessor.getCommand() != StompCommand.CONNECT) {
            return message;
        }


        // STEP 3: EXTRACT THE AUTHORIZATION HEADER
        //
        // The frontend sends its JWT in the STOMP CONNECT headers.
        //
        // Example:
        //
        // CONNECT
        // Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
        //
        // getFirstNativeHeader() retrieves the value of the specified
        // native STOMP header.
        //
        // IMPORTANT:
        // This is the Authorization header inside the STOMP CONNECT
        // frame, NOT the Authorization header from the HTTP handshake.
        var authorization = accessor.getFirstNativeHeader(
                HttpHeaders.AUTHORIZATION
        );


        // STEP 4: CHECK WHETHER THE AUTHORIZATION HEADER IS VALID
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new IllegalArgumentException(
                    "WebSocket Authorization header is required"
            );
        }


        // STEP 5: EXTRACT AND VALIDATE THE JWT
        //
        // authorization.substring(7) removes the first 7 characters:
        //
        // "Bearer " = 7 characters
        //
        // Example:
        //
        // Before:
        // Bearer eyJhbGciOiJIUzI1NiJ9...
        //
        // After:
        // eyJhbGciOiJIUzI1NiJ9...
        //
        // The extracted JWT is passed to JwtService.
        //
        // jwtService.parse() processes the token and, assuming your
        // JwtService implementation verifies it, returns the authenticated
        // user's Principal.
        //
        // A Principal represents the identity of the authenticated user.
        var principal = jwtService.parse(authorization.substring(7));


        // STEP 6: ATTACH THE AUTHENTICATED USER TO THE STOMP SESSION
        //
        // Associate the Principal returned by JwtService with this
        // STOMP connection.
        //
        // Spring can now identify which authenticated user owns
        // this WebSocket session.
        //
        // This is important for user-specific message delivery.
        //
        // For example, our Redis subscriber later calls:
        //
        // simpMessagingTemplate.convertAndSendToUser(
        //     userId,
        //     "/queue/events",
        //     event
        // );
        //
        // Spring uses the Principal's name to find the matching
        // user's WebSocket session.
        accessor.setUser(principal);


        // STEP 7: RETURN THE MESSAGE
        //
        // Authentication succeeded.
        //
        // Return the message so Spring can continue processing
        // the STOMP CONNECT message and establish the STOMP session.
        return message;
    }

}
