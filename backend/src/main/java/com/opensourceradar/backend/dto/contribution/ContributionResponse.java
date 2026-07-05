package com.opensourceradar.backend.dto.contribution;

import com.opensourceradar.backend.enums.IssueStatus;
import java.time.Instant;
import java.util.UUID;

public record ContributionResponse(
    UUID id,
    IssueStatus status,
    Instant submittedAt,
    Instant mergedAt,
    Integer pointsAwarded,
    UUID repositoryId,
    UUID issueId) {}
