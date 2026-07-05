package com.opensourceradar.backend.dto.user;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String username,
    String displayName,
    String avatarUrl,
    boolean active,
    Instant createdAt) {}
