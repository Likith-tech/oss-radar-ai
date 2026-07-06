package com.opensourceradar.backend.dto.repositorymetrics;

import java.time.Instant;
import java.util.UUID;

public record RepositoryMetricsResponse(
    UUID id,
    Double popularityScore,
    Double communityScore,
    Double maintenanceScore,
    Double contributionScore,
    Double velocityScore,
    Double beginnerFriendlinessScore,
    Double healthScore,
    int contributorsCount,
    int releasesCount,
    Instant latestCommitAt,
    Instant computedAt,
    String modelVersion,
    UUID repositoryId) {}
