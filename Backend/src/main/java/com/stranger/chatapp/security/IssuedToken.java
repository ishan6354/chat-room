package com.stranger.chatapp.security;

import java.time.Instant;

public record IssuedToken(String value , Instant expiresAt ) {
}
