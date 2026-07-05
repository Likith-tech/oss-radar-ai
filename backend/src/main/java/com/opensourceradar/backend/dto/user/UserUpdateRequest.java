package com.opensourceradar.backend.dto.user;

import jakarta.validation.constraints.Size;

public record UserUpdateRequest(@Size(max = 100) String displayName, String avatarUrl) {}
