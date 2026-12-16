package com.stranger.chatapp.service.interfaces;

import com.stranger.chatapp.domain.DeviceRegistration;

import java.util.UUID;

public interface PushNotificationProvider {
    void send(
            DeviceRegistration device,
            UUID conversationId,
            UUID messageId,
            String title,
            String body
    );
}
