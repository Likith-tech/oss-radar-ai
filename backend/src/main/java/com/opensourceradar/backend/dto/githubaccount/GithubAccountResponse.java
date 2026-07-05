package com.opensourceradar.backend.dto.githubaccount;

import java.time.Instant;
import java.util.UUID;

public record GithubAccountResponse(
    UUID id,
    Long githubId,
    String githubUsername,
    String avatarUrl,
    String profileUrl,
    Instant connectedAt) {}
