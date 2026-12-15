package com.stranger.chatapp.messaging;

import com.stranger.chatapp.api.dto.event.RealtimeEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class RedisRealtimePublisher {
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final String channel;


    public RedisRealtimePublisher(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            @Value("${chathub.messaging.realtime-channel}")
            String channel) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.channel = channel;
    }

    public void publish(RealtimeEvent event) {

        try {

            // Redis will receive JSON string, not the Java object itself.
            var payload = objectMapper.writeValueAsString(event);


            // Publish the JSON payload to the configured Redis Pub/Sub channel.
            //
            // channel = The Redis channel where we want to publish the event.
            // payload = The JSON message we want to publish.
            //
            // Redis receives a PUBLISH command and broadcasts this message
            // to all subscribers currently listening to this channel.
            //
            // Our RedisMessageListenerContainer has registered
            // RedisRealtimeSubscriber as a listener for this channel.
            //
            // When Redis delivers the message, the subscriber's onMessage()
            // method gets invoked.
            //
            // IMPORTANT: This does NOT store the event in Redis.
            // Redis Pub/Sub only broadcasts messages to active subscribers.
            redisTemplate.convertAndSend(channel, payload);

        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "Could not serialize realtime event", exception);
        }
    }
}
