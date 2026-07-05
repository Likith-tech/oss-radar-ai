package com.opensourceradar.backend.dto.contribution;

import com.opensourceradar.backend.enums.IssueStatus;
import java.time.Instant;

public record ContributionUpdateRequest(
    IssueStatus status, Instant mergedAt, Integer pointsAwarded) {}
