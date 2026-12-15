package com.stranger.chatapp.config;

import com.stranger.chatapp.messaging.RedisRealtimeSubscriber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
public class RedisConfig {

    @Bean
    RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            RedisRealtimeSubscriber subscriber,
            @Value("${chathub.messaging.realtime-channel}")
            String channel
    ) {

        // CREATE THE REDIS MESSAGE LISTENER CONTAINER
        //
        // RedisMessageListenerContainer is a Spring class that manages
        // subscriptions to Redis Pub/Sub channels.
        //
        // It handles the Redis connection and listens for incoming
        // messages. When a message arrives, it invokes the appropriate
        // MessageListener's onMessage() method.
        var container = new RedisMessageListenerContainer();


        // PROVIDE THE REDIS CONNECTION
        //
        // RedisConnectionFactory is responsible for creating
        // connections to our Redis server.
        //
        // Spring Boot typically creates this bean automatically
        // using the Redis configuration in application.yaml.
        //
        // The container uses this factory to connect to Redis
        // and listen for messages.
        container.setConnectionFactory(connectionFactory);


        // REGISTER OUR SUBSCRIBER AND THE CHANNEL IT SHOULD LISTEN TO
        //
        // First argument: subscriber
        // This is our RedisRealtimeSubscriber object.
        // It implements MessageListener and contains the onMessage()
        // method that processes messages received from Redis.
        //
        // Second argument: new ChannelTopic(channel)
        // This identifies the Redis Pub/Sub channel to listen to.
        //
        // "channel" comes from application.yaml through @Value.
        // For example: chat-realtime
        //
        // We are telling the container:
        // "Whenever a message arrives on this Redis channel,
        // pass it to RedisRealtimeSubscriber."
        //
        // Internally, the container manages the subscription to
        // this channel in Redis.
        container.addMessageListener(
                subscriber,
                new ChannelTopic(channel)
        );


        // RETURN THE CONFIGURED CONTAINER
        // Once started, it listens for Redis messages.
        return container;
    }
}


