package com.stranger.chatapp.messaging;

import com.stranger.chatapp.api.dto.event.RealtimeEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class RedisRealtimeSubscriber implements MessageListener {
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(
            Message message,
            byte[] pattern
    ) {
        try {

            // REDIS MESSAGE RECEIVED
            //
            // Spring invokes this method when Redis delivers a message
            // on the channel to which this subscriber is listening.
            //
            // The RedisMessageListenerContainer is responsible for
            // receiving the Redis message and invoking this method.
            //
            // message = The actual message received from Redis.
            // pattern = The subscription pattern, if pattern-based
            //            subscription was used. It can be null when
            //            listening to a direct channel using ChannelTopic.


            // DESERIALIZATION: JSON STRING -> JAVA OBJECT
            var event = objectMapper.readValue(
                    new String(
                            message.getBody(),
                            StandardCharsets.UTF_8
                    ),
                    RealtimeEvent.class
            );


            // SEND EVENT TO THE INTENDED WEBSOCKET USER
            //
            // convertAndSendToUser() sends this event to the WebSocket
            // session(s) belonging to a particular authenticated user.
            //
            // 1st argument:
            // event.targetUserId().toString()
            //
            // Identifies the recipient user.
            // Spring compares this value with the authenticated
            // Principal's name associated with the WebSocket session.
            //
            // Remember:
            // In WebSocketAuthInterceptor, we used:
            // accessor.setUser(principal);
            //
            // The Principal's name must match this targetUserId.
            //
            // 2nd argument:
            // "/queue/events"
            //
            // The destination where the event should be delivered.
            // We don't include "/user" here because Spring handles
            // user-specific destination resolution automatically.
            //
            // 3rd argument:
            // event
            //
            // The actual RealtimeEvent object being sent.
            //
            // The frontend subscribes to:
            // /user/queue/events
            //
            // Spring's message broker delivers the event to the
            // matching user's connected WebSocket session(s).
            simpMessagingTemplate.convertAndSendToUser(
                    event.targetUserId().toString(),
                    "/queue/events",
                    event
            );

        } catch (JacksonException ignored) {

        }

    }
}
