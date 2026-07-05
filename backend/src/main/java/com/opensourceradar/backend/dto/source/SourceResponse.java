package com.opensourceradar.backend.dto.source;

import com.opensourceradar.backend.enums.RepositorySource;
import java.time.Instant;
import java.util.UUID;

public record SourceResponse(
    UUID id,
    String name,
    RepositorySource type,
    String baseUrl,
    String apiBaseUrl,
    boolean active,
    Instant lastSyncedAt) {}
